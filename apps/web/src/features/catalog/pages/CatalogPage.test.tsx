import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { ThemeProvider } from '@mui/material'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { appTheme } from '../../../app/theme'
import { CatalogPage } from './CatalogPage'
import * as catalogApi from '../api/catalogApi'

vi.mock('../api/catalogApi')

function renderCatalogPage() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })

  return render(
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={appTheme}>
        <CatalogPage />
      </ThemeProvider>
    </QueryClientProvider>,
  )
}

describe('CatalogPage', () => {
  beforeEach(() => {
    vi.resetAllMocks()

    vi.mocked(catalogApi.listUnits).mockResolvedValue({
      content: [
        {
          id: 'unit-1',
          code: 'UNIT-01',
          name: 'Compression Alpha',
          status: 'ACTIVE',
          createdAt: '2026-04-01T10:00:00Z',
          updatedAt: '2026-04-09T10:00:00Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      size: 10,
      number: 0,
    })

    vi.mocked(catalogApi.listEquipment).mockResolvedValue({
      content: [
        {
          id: 'equipment-1',
          unitId: 'unit-1',
          unitCode: 'UNIT-01',
          unitName: 'Compression Alpha',
          code: 'EQ-01',
          name: 'Vent stack',
          status: 'ACTIVE',
          createdAt: '2026-04-01T10:00:00Z',
          updatedAt: '2026-04-09T10:00:00Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      size: 10,
      number: 0,
    })

    vi.mocked(catalogApi.listReasons).mockResolvedValue({
      content: [
        {
          id: 'reason-1',
          code: 'RS-01',
          name: 'Startup purge',
          description: 'Controlled startup purge',
          status: 'ACTIVE',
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

  it('renders the units surface by default', async () => {
    renderCatalogPage()

    expect(await screen.findByText('Compression Alpha')).toBeInTheDocument()
    expect(catalogApi.listUnits).toHaveBeenCalled()
  })

  it('switches to the equipment tab and loads equipment data', async () => {
    renderCatalogPage()
    const user = userEvent.setup()
    const tabList = screen.getAllByRole('tablist')[0]

    await user.click(within(tabList).getByRole('tab', { name: 'Equipment' }))

    expect(await screen.findByText('Vent stack')).toBeInTheDocument()
    expect(catalogApi.listEquipment).toHaveBeenCalled()
  })

  it('submits the create-unit form', async () => {
    vi.mocked(catalogApi.createUnit).mockResolvedValue({
      id: 'unit-2',
      code: 'UNIT-02',
      name: 'Compression Beta',
      status: 'ACTIVE',
      createdAt: '2026-04-09T12:00:00Z',
      updatedAt: '2026-04-09T12:00:00Z',
    })

    renderCatalogPage()
    const user = userEvent.setup()

    await user.click((await screen.findAllByRole('button', { name: 'Create unit' }))[0])
    const dialog = await screen.findByRole('dialog', { name: 'Create unit' })

    await user.type(within(dialog).getByLabelText('Code'), 'UNIT-02')
    await user.type(within(dialog).getByLabelText('Name'), 'Compression Beta')
    await user.click(within(dialog).getByRole('button', { name: 'Create unit' }))

    await waitFor(() => {
      expect(catalogApi.createUnit).toHaveBeenCalled()
      expect(vi.mocked(catalogApi.createUnit).mock.calls[0]?.[0]).toEqual({
        code: 'UNIT-02',
        name: 'Compression Beta',
        status: 'ACTIVE',
      })
    })
  })
})