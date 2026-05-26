import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ThemeProvider } from '@mui/material'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { appTheme } from '../../../app/theme'
import { ReportsPage } from './ReportsPage'
import * as catalogApi from '../../catalog/api/catalogApi'
import * as reportsApi from '../api/reportsApi'

vi.mock('../../catalog/api/catalogApi')
vi.mock('../api/reportsApi')

function renderReportsPage() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })

  return render(
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={appTheme}>
        <ReportsPage />
      </ThemeProvider>
    </QueryClientProvider>,
  )
}

describe('ReportsPage', () => {
  beforeEach(() => {
    vi.resetAllMocks()
    vi.stubGlobal('URL', {
      createObjectURL: vi.fn(() => 'blob:report'),
      revokeObjectURL: vi.fn(),
    })

    vi.mocked(catalogApi.listUnits).mockResolvedValue({
      content: [{ id: 'unit-1', code: 'UNIT-01', name: 'Compression Alpha', status: 'ACTIVE', createdAt: '2026-04-01T10:00:00Z', updatedAt: '2026-04-01T10:00:00Z' }],
      totalElements: 1,
      totalPages: 1,
      size: 100,
      number: 0,
    })

    vi.mocked(catalogApi.listEquipment).mockResolvedValue({
      content: [{ id: 'equipment-1', unitId: 'unit-1', unitCode: 'UNIT-01', unitName: 'Compression Alpha', code: 'EQ-01', name: 'Vent Stack', status: 'ACTIVE', createdAt: '2026-04-01T10:00:00Z', updatedAt: '2026-04-01T10:00:00Z' }],
      totalElements: 1,
      totalPages: 1,
      size: 100,
      number: 0,
    })

    vi.mocked(reportsApi.listEventReports).mockResolvedValue({
      content: [
        {
          eventId: 'event-1',
          unitId: 'unit-1',
          unitCode: 'UNIT-01',
          unitName: 'Compression Alpha',
          equipmentId: 'equipment-1',
          equipmentCode: 'EQ-01',
          equipmentName: 'Vent Stack',
          reasonId: 'reason-1',
          reasonCode: 'MAINT',
          reasonName: 'Maintenance',
          occurredAt: '2026-04-09T10:30:00Z',
          burnedVolume: 18.5,
          description: 'Projected report row',
          status: 'APPROVED',
          workflowId: 'workflow-1',
          workflowStatus: 'APPROVED',
          submissionCount: 1,
          attachmentCount: 1,
          submittedAt: '2026-04-09T11:00:00Z',
          lastWorkflowActionAt: '2026-04-09T11:10:00Z',
          createdAt: '2026-04-09T10:30:00Z',
          updatedAt: '2026-04-09T11:10:00Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      size: 20,
      number: 0,
    })
  })

  it('renders report rows and triggers csv export', async () => {
    vi.mocked(reportsApi.exportEventReportsCsv).mockResolvedValue(new Blob(['csv']))
    renderReportsPage()
    const user = userEvent.setup()

    expect(await screen.findByText('Projected report row')).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Export CSV' }))

    await waitFor(() => {
      expect(reportsApi.exportEventReportsCsv).toHaveBeenCalled()
    })
  })
})