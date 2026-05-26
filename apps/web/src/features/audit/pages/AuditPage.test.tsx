import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ThemeProvider } from '@mui/material'
import { render, screen } from '@testing-library/react'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { appTheme } from '../../../app/theme'
import { AuditPage } from './AuditPage'
import * as auditApi from '../api/auditApi'

vi.mock('../api/auditApi')

function renderAuditPage() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })

  return render(
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={appTheme}>
        <AuditPage />
      </ThemeProvider>
    </QueryClientProvider>,
  )
}

describe('AuditPage', () => {
  beforeEach(() => {
    vi.resetAllMocks()

    vi.mocked(auditApi.listAuditRecords).mockResolvedValue({
      content: [
        {
          id: 'audit-1',
          sourceModule: 'WORKFLOW',
          actionType: 'WORKFLOW_APPROVED',
          aggregateType: 'WORKFLOW',
          aggregateId: 'workflow-1',
          actorUserId: 'manager-1',
          actorDisplayName: 'Case Manager',
          actorEmail: 'manager@dataflare.local',
          correlationId: 'corr-123',
          payload: { eventId: 'event-1', note: 'approved' },
          occurredAt: '2026-04-09T11:10:00Z',
          recordedAt: '2026-04-09T11:10:01Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      size: 20,
      number: 0,
    })
  })

  it('renders audit records and payload details', async () => {
    renderAuditPage()

    expect((await screen.findAllByText('Workflow Approved')).length).toBeGreaterThan(0)
    expect(screen.getByText('Case Manager · manager@dataflare.local')).toBeInTheDocument()
    expect(screen.getByText(/"eventId": "event-1"/)).toBeInTheDocument()
  })
})