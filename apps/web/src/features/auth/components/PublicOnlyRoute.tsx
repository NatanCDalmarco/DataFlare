import type { PropsWithChildren } from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../application/AuthProvider'
import { AppStateScreen } from '../../../shared/ui/AppStateScreen'

export function PublicOnlyRoute({ children }: PropsWithChildren) {
  const { isAuthenticated, isResolvingSession } = useAuth()

  if (isAuthenticated && isResolvingSession) {
    return (
      <AppStateScreen
        title="Restoring authenticated session"
        description="Finishing session recovery before redirecting you into the control room."
        loading
      />
    )
  }

  if (isAuthenticated) {
    return <Navigate to="/" replace />
  }

  return <>{children}</>
}
