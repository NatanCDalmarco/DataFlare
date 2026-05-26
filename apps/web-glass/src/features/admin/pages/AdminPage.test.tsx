import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ThemeProvider } from '@mui/material'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { appTheme } from '../../../app/theme'
import { AdminPage } from './AdminPage'
import * as usersApi from '../api/usersApi'

vi.mock('../api/usersApi')

function renderAdminPage() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })

  return render(
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={appTheme}>
        <AdminPage />
      </ThemeProvider>
    </QueryClientProvider>,
  )
}

describe('AdminPage', () => {
  beforeEach(() => {
    vi.resetAllMocks()

    vi.mocked(usersApi.listUsers).mockResolvedValue({
      content: [
        {
          id: 'user-1',
          email: 'admin@dataflare.local',
          displayName: 'Admin Operator',
          status: 'ACTIVE',
          roles: ['ADMIN'],
          createdAt: '2026-04-01T10:00:00Z',
          updatedAt: '2026-04-09T10:00:00Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      size: 10,
      number: 0,
    })
  })

  it('renders the managed user table from the backend query', async () => {
    renderAdminPage()

    expect(await screen.findByText('Admin Operator')).toBeInTheDocument()
    expect(usersApi.listUsers).toHaveBeenCalled()
  })

  it('submits the create-user form', async () => {
    vi.mocked(usersApi.createUser).mockResolvedValue({
      id: 'user-2',
      email: 'operator@dataflare.local',
      displayName: 'Field Operator',
      status: 'ACTIVE',
      roles: ['OPERATOR'],
      createdAt: '2026-04-09T12:00:00Z',
      updatedAt: '2026-04-09T12:00:00Z',
    })

    renderAdminPage()
    const user = userEvent.setup()

    await user.click((await screen.findAllByRole('button', { name: /^Create user$/ }))[0])
    const dialog = await screen.findByRole('dialog', { name: 'Create user' })

    await user.type(within(dialog).getByLabelText('Email'), 'operator@dataflare.local')
    await user.clear(within(dialog).getByLabelText('Display name'))
    await user.type(within(dialog).getByLabelText('Display name'), 'Field Operator')
    await user.type(within(dialog).getByLabelText('Temporary password'), 'Operator123!')
    await user.click(within(dialog).getByRole('checkbox', { name: 'ADMIN' }))
    await user.click(within(dialog).getByRole('button', { name: 'Create user' }))

    await waitFor(() => {
      expect(usersApi.createUser).toHaveBeenCalled()
      expect(vi.mocked(usersApi.createUser).mock.calls[0]?.[0]).toEqual({
        email: 'operator@dataflare.local',
        displayName: 'Field Operator',
        password: 'Operator123!',
        status: 'ACTIVE',
        roles: ['OPERATOR', 'ADMIN'],
      })
    })
  }, 15000)
})
