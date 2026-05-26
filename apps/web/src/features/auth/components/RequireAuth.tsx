import type { PropsWithChildren } from 'react'
import { Button, Stack } from '@mui/material'
import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../application/AuthProvider'
import { AppStateScreen } from '../../../shared/ui/AppStateScreen'

export function RequireAuth({ children }: PropsWithChildren) {
  const location = useLocation()
  const { isAuthenticated, isResolvingSession, sessionErrorMessage, retrySession, logout } = useAuth()

  if (!isAuthenticated) {
    return <Navigate to="/auth/login" replace state={{ from: location }} />
  }

  if (isResolvingSession) {
    return (
      <AppStateScreen
        title="Restoring authenticated session"
        description="The shell is validating your current token set before protected routes are rendered."
        loading
      />
    )
  }

  if (sessionErrorMessage) {
    return (
      <AppStateScreen
        title="Unable to restore your session"
        description={sessionErrorMessage}
        actions={
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5}>
            <Button variant="contained" onClick={() => void retrySession()}>
              Retry session
            </Button>
            <Button variant="outlined" onClick={logout}>
              Return to login
            </Button>
          </Stack>
        }
      />
    )
  }

  return <>{children}</>
}
