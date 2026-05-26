import axios from 'axios'
import { clearAuthSession, getAccessToken, getRefreshToken, writeAuthSession } from '../../features/auth/application/authStorage'
import type { AuthSession } from '../../features/auth/model/auth'

export const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:38080/api/v1'

export const authHttpClient = axios.create({
  baseURL: apiBaseUrl,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
})

export const httpClient = axios.create({
  baseURL: apiBaseUrl,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
})

httpClient.interceptors.request.use((config) => {
  const accessToken = getAccessToken()

  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }

  return config
})

let refreshRequest: Promise<AuthSession> | null = null

function isAuthRequest(url?: string) {
  return Boolean(url?.includes('/auth/login') || url?.includes('/auth/refresh'))
}

async function refreshAuthSession() {
  const refreshToken = getRefreshToken()

  if (!refreshToken) {
    throw new Error('No refresh token available.')
  }

  if (!refreshRequest) {
    refreshRequest = authHttpClient
      .post<AuthSession>('/auth/refresh', { refreshToken })
      .then((response) => {
        writeAuthSession(response.data)
        return response.data
      })
      .catch((error) => {
        clearAuthSession()
        throw error
      })
      .finally(() => {
        refreshRequest = null
      })
  }

  return refreshRequest
}

httpClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config as (typeof error.config & { _retry?: boolean }) | undefined

    if (!originalRequest || error.response?.status !== 401 || originalRequest._retry || isAuthRequest(originalRequest.url)) {
      throw error
    }

    if (!getRefreshToken()) {
      clearAuthSession()
      throw error
    }

    originalRequest._retry = true

    try {
      const refreshedSession = await refreshAuthSession()
      originalRequest.headers = originalRequest.headers ?? {}
      originalRequest.headers.Authorization = `Bearer ${refreshedSession.accessToken}`
      return httpClient(originalRequest)
    } catch {
      throw error
    }
  },
)