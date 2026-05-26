import type { AuthSession } from '../model/auth'

const AUTH_SESSION_KEY = 'dataflare.auth-session'
const AUTH_SESSION_EVENT = 'dataflare:auth-session-changed'

function dispatchAuthSessionChanged() {
  if (typeof window === 'undefined') {
    return
  }

  window.dispatchEvent(new Event(AUTH_SESSION_EVENT))
}

export function readAuthSession(): AuthSession | null {
  if (typeof window === 'undefined') {
    return null
  }

  const serializedSession = window.localStorage.getItem(AUTH_SESSION_KEY)

  if (!serializedSession) {
    return null
  }

  try {
    return JSON.parse(serializedSession) as AuthSession
  } catch {
    window.localStorage.removeItem(AUTH_SESSION_KEY)
    return null
  }
}

export function writeAuthSession(session: AuthSession) {
  if (typeof window === 'undefined') {
    return
  }

  window.localStorage.setItem(AUTH_SESSION_KEY, JSON.stringify(session))
  dispatchAuthSessionChanged()
}

export function clearAuthSession() {
  if (typeof window === 'undefined') {
    return
  }

  window.localStorage.removeItem(AUTH_SESSION_KEY)
  dispatchAuthSessionChanged()
}

export function getAccessToken() {
  return readAuthSession()?.accessToken ?? null
}

export function getRefreshToken() {
  return readAuthSession()?.refreshToken ?? null
}

export function subscribeToAuthSession(callback: () => void) {
  if (typeof window === 'undefined') {
    return () => undefined
  }

  const handleStorage = (event: StorageEvent) => {
    if (event.key === AUTH_SESSION_KEY) {
      callback()
    }
  }

  window.addEventListener('storage', handleStorage)
  window.addEventListener(AUTH_SESSION_EVENT, callback)

  return () => {
    window.removeEventListener('storage', handleStorage)
    window.removeEventListener(AUTH_SESSION_EVENT, callback)
  }
}
