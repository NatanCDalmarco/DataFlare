import type { PropsWithChildren } from 'react'
import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { fetchCurrentUser, loginRequest } from '../api/authApi'
import { clearAuthSession, readAuthSession, subscribeToAuthSession, writeAuthSession } from './authStorage'
import type { AuthSession, AuthenticatedUser, LoginInput, RoleName } from '../model/auth'
import { getApiErrorMessage } from '../../../shared/api/apiError'

type AuthContextValue = {
  session: AuthSession | null
  currentUser: AuthenticatedUser | null
  isAuthenticated: boolean
  isResolvingSession: boolean
  isLoggingIn: boolean
  loginErrorMessage: string | null
  sessionErrorMessage: string | null
  login: (input: LoginInput) => Promise<void>
  logout: () => void
  retrySession: () => Promise<unknown>
  clearLoginError: () => void
  hasAnyRole: (roles: RoleName[]) => boolean
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: PropsWithChildren) {
  const queryClient = useQueryClient()
  const [session, setSession] = useState<AuthSession | null>(() => readAuthSession())

  useEffect(() => subscribeToAuthSession(() => setSession(readAuthSession())), [])

  const currentUserQuery = useQuery({
    queryKey: ['auth', 'current-user', session?.accessToken ?? 'anonymous'],
    queryFn: fetchCurrentUser,
    enabled: Boolean(session?.accessToken),
    retry: false,
    staleTime: 60_000,
  })

  const loginMutation = useMutation({
    mutationFn: loginRequest,
    onSuccess: (nextSession) => {
      writeAuthSession(nextSession)
      queryClient.setQueryData(['auth', 'current-user', nextSession.accessToken], nextSession.user)
    },
  })

  const logout = () => {
    clearAuthSession()
    void queryClient.cancelQueries({ queryKey: ['auth'] })
    queryClient.removeQueries({ queryKey: ['auth'] })
  }

  const currentUser = currentUserQuery.data ?? loginMutation.data?.user ?? null
  const isResolvingSession = Boolean(session?.accessToken) && currentUserQuery.isPending && !currentUser
  const sessionErrorMessage =
    session?.accessToken && currentUserQuery.isError && !currentUser
      ? getApiErrorMessage(currentUserQuery.error, 'Unable to restore the current session.')
      : null

  const value = useMemo<AuthContextValue>(
    () => ({
      session,
      currentUser,
      isAuthenticated: Boolean(session?.accessToken),
      isResolvingSession,
      isLoggingIn: loginMutation.isPending,
      loginErrorMessage: loginMutation.isError
        ? getApiErrorMessage(loginMutation.error, 'Unable to sign in with those credentials.')
        : null,
      sessionErrorMessage,
      login: async (input) => {
        await loginMutation.mutateAsync(input)
      },
      logout,
      retrySession: async () => currentUserQuery.refetch(),
      clearLoginError: () => loginMutation.reset(),
      hasAnyRole: (roles) => {
        if (!currentUser) {
          return false
        }

        return roles.some((role) => currentUser.roles.includes(role))
      },
    }),
    [currentUser, currentUserQuery, isResolvingSession, loginMutation, session, sessionErrorMessage],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)

  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider.')
  }

  return context
}
