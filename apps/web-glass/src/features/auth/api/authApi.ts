import { authHttpClient, httpClient } from '../../../shared/api/httpClient'
import type { AuthSession, CurrentUserResponse, LoginInput } from '../model/auth'

export async function loginRequest(input: LoginInput) {
  const response = await authHttpClient.post<AuthSession>('/auth/login', input)
  return response.data
}

export async function fetchCurrentUser() {
  const response = await httpClient.get<CurrentUserResponse>('/auth/me')
  return response.data.user
}
