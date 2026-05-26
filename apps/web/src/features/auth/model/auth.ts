export type RoleName = 'ADMIN' | 'OPERATOR' | 'SUPERVISOR' | 'MANAGER' | 'AUDITOR'

export type AuthenticatedUser = {
  id: string
  email: string
  displayName: string
  roles: RoleName[]
}

export type AuthSession = {
  accessToken: string
  accessTokenExpiresAt: string
  refreshToken: string
  refreshTokenExpiresAt: string
  user: AuthenticatedUser
}

export type LoginInput = {
  email: string
  password: string
}

export type CurrentUserResponse = {
  user: AuthenticatedUser
}
