import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { AppShell } from './AppShell'

const authState = {
  currentUser: {
    id: 'admin-id',
    email: 'admin@dataflare.local',
    displayName: 'Admin Operator',
    roles: ['ADMIN'] as Array<'ADMIN' | 'OPERATOR' | 'SUPERVISOR' | 'MANAGER' | 'AUDITOR'>,
  },
  logout: vi.fn(),
}

vi.mock('../../features/auth/application/AuthProvider', () => ({
  useAuth: () => authState,
}))

describe('AppShell', () => {
  beforeEach(() => {
    authState.currentUser = {
      id: 'admin-id',
      email: 'admin@dataflare.local',
      displayName: 'Admin Operator',
      roles: ['ADMIN'],
    }
  })

  it('shows admin navigation for admin users', () => {
    const { container } = render(
      <MemoryRouter initialEntries={['/admin']}>
        <Routes>
          <Route path="/" element={<AppShell />}>
            <Route index element={<div>Overview</div>} />
            <Route path="admin" element={<div>Admin route</div>} />
          </Route>
        </Routes>
      </MemoryRouter>,
    )

    expect(container.querySelectorAll('a[href="/admin"]').length).toBeGreaterThan(0)
    expect(screen.getAllByText('Admin Operator').length).toBeGreaterThan(0)
    expect(screen.getByRole('button', { name: 'Sign out' })).toBeInTheDocument()
  }, 10000)

  it('hides admin navigation for operator users', () => {
    authState.currentUser = {
      id: 'operator-id',
      email: 'operator@dataflare.local',
      displayName: 'Field Operator',
      roles: ['OPERATOR'],
    }

    const { container } = render(
      <MemoryRouter initialEntries={['/events']}>
        <Routes>
          <Route path="/" element={<AppShell />}>
            <Route index element={<div>Overview</div>} />
            <Route path="events" element={<div>Events route</div>} />
          </Route>
        </Routes>
      </MemoryRouter>,
    )

    expect(container.querySelectorAll('a[href="/admin"]')).toHaveLength(0)
    expect(screen.getAllByText('Field Operator').length).toBeGreaterThan(0)
  })
})