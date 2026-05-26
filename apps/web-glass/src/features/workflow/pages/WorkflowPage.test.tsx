import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ThemeProvider } from '@mui/material'
import { fireEvent, render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { appTheme } from '../../../app/theme'
import { WorkflowPage } from './WorkflowPage'
import * as catalogApi from '../../catalog/api/catalogApi'
import * as workflowApi from '../api/workflowApi'

vi.mock('../../catalog/api/catalogApi')
vi.mock('../api/workflowApi')

const authState = {
  hasAnyRole: (roles: string[]) => roles.includes('MANAGER'),
}

vi.mock('../../auth/application/AuthProvider', () => ({
  useAuth: () => authState,
}))

function renderWorkflowPage() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })

  return render(
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={appTheme}>
        <WorkflowPage />
      </ThemeProvider>
    </QueryClientProvider>,
  )
}

describe('WorkflowPage', () => {
  beforeEach(() => {
    vi.resetAllMocks()

    vi.mocked(catalogApi.listUnits).mockResolvedValue({
      content: [{ id: 'unit-1', code: 'UNIT-01', name: 'Compression Alpha', status: 'ACTIVE', createdAt: '2026-04-01T10:00:00Z', updatedAt: '2026-04-01T10:00:00Z' }],
      totalElements: 1,
      totalPages: 1,
      size: 100,
      number: 0,
    })

    vi.mocked(workflowApi.listWorkflowInbox).mockResolvedValue({
      content: [
        {
          eventId: 'event-1',
          workflowId: 'workflow-1',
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
          description: 'Workflow review candidate',
          eventStatus: 'UNDER_REVIEW',
          workflowStatus: 'UNDER_REVIEW',
          submissionCount: 1,
          attachmentCount: 2,
          submittedAt: '2026-04-09T11:00:00Z',
          lastWorkflowActionAt: '2026-04-09T11:10:00Z',
          createdAt: '2026-04-09T10:30:00Z',
          updatedAt: '2026-04-09T11:10:00Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      size: 12,
      number: 0,
    })

    vi.mocked(workflowApi.getWorkflow).mockResolvedValue({
      workflowId: 'workflow-1',
      eventId: 'event-1',
      status: 'UNDER_REVIEW',
      submissionCount: 1,
      lastActionAt: '2026-04-09T11:10:00Z',
      createdAt: '2026-04-09T11:00:00Z',
      updatedAt: '2026-04-09T11:10:00Z',
      decisions: [
        {
          id: 'decision-1',
          actionType: 'REVIEW_STARTED',
          fromStatus: 'SUBMITTED',
          toStatus: 'UNDER_REVIEW',
          actorUserId: 'manager-1',
          actorDisplayName: 'Case Manager',
          actorEmail: 'manager@dataflare.local',
          justification: 'Ready for approval.',
          createdAt: '2026-04-09T11:10:00Z',
        },
      ],
    })
  })

  it('renders the inbox and approves the selected event', async () => {
    vi.mocked(workflowApi.approveWorkflow).mockResolvedValue({
      workflowId: 'workflow-1',
      eventId: 'event-1',
      status: 'APPROVED',
      submissionCount: 1,
      lastActionAt: '2026-04-09T11:15:00Z',
      createdAt: '2026-04-09T11:00:00Z',
      updatedAt: '2026-04-09T11:15:00Z',
      decisions: [],
    })

    renderWorkflowPage()
    const user = userEvent.setup()

    expect((await screen.findAllByText('Workflow review candidate')).length).toBeGreaterThan(0)
    expect(await screen.findByText('Ready for approval.')).toBeInTheDocument()

    await user.click(screen.getByRole('button', { name: 'Approve event' }))
    const dialog = await screen.findByRole('dialog')
    fireEvent.change(within(dialog).getByRole('textbox', { name: /Justification/i }), {
      target: { value: 'Approved after manager review.' },
    })
    await user.click(within(dialog).getByRole('button', { name: 'Approve event' }))

    await waitFor(() => {
      expect(workflowApi.approveWorkflow).toHaveBeenCalled()
      expect(vi.mocked(workflowApi.approveWorkflow).mock.calls[0]).toEqual(['event-1', 'Approved after manager review.'])
    })
  }, 20000)
})