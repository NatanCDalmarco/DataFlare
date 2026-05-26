import type { PropsWithChildren } from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../application/AuthProvider'
import type { RoleName } from '../model/auth'

type RoleGuardProps = PropsWithChildren<{
  roles: RoleName[]
}>

export function RoleGuard({ roles, children }: RoleGuardProps) {
  const { hasAnyRole } = useAuth()

  if (!hasAnyRole(roles)) {
    return <Navigate to="/unauthorized" replace />
  }

  return <>{children}</>
}
