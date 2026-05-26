import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { RequireAuth } from './RequireAuth'

const authState = {
  isAuthenticated: false,
  isResolvingSession: false,
  sessionErrorMessage: null as string | null,
  retrySession: vi.fn(async () => undefined),
  logout: vi.fn(),
}

vi.mock('../application/AuthProvider', () => ({
  useAuth: () => authState,
}))

describe('RequireAuth', () => {
  beforeEach(() => {
    authState.isAuthenticated = false
    authState.isResolvingSession = false
    authState.sessionErrorMessage = null
  })

  it('redirects anonymous users to the login route', () => {
    render(
      <MemoryRouter initialEntries={['/protected']}>
        <Routes>
          <Route path="/auth/login" element={<div>Login page</div>} />
          <Route
            path="/protected"
            element={
              <RequireAuth>
                <div>Protected content</div>
              </RequireAuth>
            }
          />
        </Routes>
      </MemoryRouter>,
    )

    expect(screen.getByText('Login page')).toBeInTheDocument()
  })

  it('shows a loading state while the session is being restored', () => {
    authState.isAuthenticated = true
    authState.isResolvingSession = true

    render(
      <MemoryRouter initialEntries={['/protected']}>
        <Routes>
          <Route
            path="/protected"
            element={
              <RequireAuth>
                <div>Protected content</div>
              </RequireAuth>
            }
          />
        </Routes>
      </MemoryRouter>,
    )

    expect(screen.getByText('Restoring authenticated session')).toBeInTheDocument()
  })
})
