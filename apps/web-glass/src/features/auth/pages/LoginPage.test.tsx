import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { LoginPage } from './LoginPage'

const authState = {
  login: vi.fn(async () => undefined),
  isLoggingIn: false,
  loginErrorMessage: null as string | null,
  clearLoginError: vi.fn(),
}

vi.mock('../application/AuthProvider', () => ({
  useAuth: () => authState,
}))

describe('LoginPage', () => {
  beforeEach(() => {
    authState.login = vi.fn(async () => undefined)
    authState.isLoggingIn = false
    authState.loginErrorMessage = null
    authState.clearLoginError = vi.fn()
  })

  it('submits credentials and redirects to the requested route', async () => {
    const user = userEvent.setup()

    render(
      <MemoryRouter initialEntries={[{ pathname: '/auth/login', state: { from: { pathname: '/reports' } } }]}>
        <Routes>
          <Route path="/auth/login" element={<LoginPage />} />
          <Route path="/reports" element={<div>Reports landing</div>} />
        </Routes>
      </MemoryRouter>,
    )

    await user.clear(screen.getByLabelText('Email'))
    await user.type(screen.getByLabelText('Email'), 'manager@dataflare.local')
    await user.clear(screen.getByLabelText('Password'))
    await user.type(screen.getByLabelText('Password'), 'Manager123!')
    await user.click(screen.getByRole('button', { name: 'Sign in' }))

    await waitFor(() => {
      expect(authState.clearLoginError).toHaveBeenCalled()
      expect(authState.login).toHaveBeenCalledWith({
        email: 'manager@dataflare.local',
        password: 'Manager123!',
      })
    })

    await waitFor(() => expect(screen.getByText('Reports landing')).toBeInTheDocument())
  })

  it('renders backend login errors', () => {
    authState.loginErrorMessage = 'Invalid credentials.'

    render(
      <MemoryRouter>
        <Routes>
          <Route path="*" element={<LoginPage />} />
        </Routes>
      </MemoryRouter>,
    )

    expect(screen.getByText('Invalid credentials.')).toBeInTheDocument()
  })
})