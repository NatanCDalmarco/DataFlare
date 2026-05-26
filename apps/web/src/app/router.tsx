import { Navigate, createBrowserRouter } from 'react-router-dom'
import { AdminPage } from '../features/admin/pages/AdminPage'
import { AuditPage } from '../features/audit/pages/AuditPage'
import { LoginPage } from '../features/auth/pages/LoginPage'
import { PublicOnlyRoute } from '../features/auth/components/PublicOnlyRoute'
import { RequireAuth } from '../features/auth/components/RequireAuth'
import { RoleGuard } from '../features/auth/components/RoleGuard'
import { UnauthorizedPage } from '../features/auth/pages/UnauthorizedPage'
import { CatalogPage } from '../features/catalog/pages/CatalogPage'
import { EventsPage } from '../features/events/pages/EventsPage'
import { DashboardPage } from '../features/overview/pages/DashboardPage'
import { ReportsPage } from '../features/reports/pages/ReportsPage'
import { WorkflowPage } from '../features/workflow/pages/WorkflowPage'
import { AppShell } from './layout/AppShell'

export const appRouter = createBrowserRouter([
  {
    path: '/auth/login',
    element: (
      <PublicOnlyRoute>
        <LoginPage />
      </PublicOnlyRoute>
    ),
  },
  {
    path: '/',
    element: (
      <RequireAuth>
        <AppShell />
      </RequireAuth>
    ),
    children: [
      { index: true, element: <DashboardPage /> },
      {
        path: 'unauthorized',
        element: <UnauthorizedPage />,
      },
      {
        path: 'admin',
        element: (
          <RoleGuard roles={['ADMIN']}>
            <AdminPage />
          </RoleGuard>
        ),
      },
      {
        path: 'catalog',
        element: (
          <RoleGuard roles={['ADMIN']}>
            <CatalogPage />
          </RoleGuard>
        ),
      },
      {
        path: 'events',
        element: (
          <RoleGuard roles={['ADMIN', 'OPERATOR']}>
            <EventsPage />
          </RoleGuard>
        ),
      },
      {
        path: 'events/new',
        element: (
          <RoleGuard roles={['ADMIN', 'OPERATOR']}>
            <EventsPage />
          </RoleGuard>
        ),
      },
      {
        path: 'events/:eventId',
        element: (
          <RoleGuard roles={['ADMIN', 'OPERATOR']}>
            <EventsPage />
          </RoleGuard>
        ),
      },
      {
        path: 'workflow',
        element: (
          <RoleGuard roles={['ADMIN', 'SUPERVISOR', 'MANAGER']}>
            <WorkflowPage />
          </RoleGuard>
        ),
      },
      {
        path: 'reports',
        element: (
          <RoleGuard roles={['ADMIN', 'MANAGER', 'AUDITOR']}>
            <ReportsPage />
          </RoleGuard>
        ),
      },
      {
        path: 'audit',
        element: (
          <RoleGuard roles={['ADMIN', 'AUDITOR']}>
            <AuditPage />
          </RoleGuard>
        ),
      },
    ],
  },
  {
    path: '*',
    element: <Navigate to="/" replace />,
  },
])