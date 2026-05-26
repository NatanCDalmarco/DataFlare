import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ThemeProvider } from '@mui/material'
import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { appTheme } from '../../../app/theme'
import { EventsPage } from './EventsPage'
import * as catalogApi from '../../catalog/api/catalogApi'
import * as eventsApi from '../api/eventsApi'
import * as workflowApi from '../../workflow/api/workflowApi'

vi.mock('../../catalog/api/catalogApi')
vi.mock('../api/eventsApi')
vi.mock('../../workflow/api/workflowApi')

const authState = {
  currentUser: {
    id: 'operator-1',
    email: 'operator@dataflare.local',
    displayName: 'Field Operator',
    roles: ['OPERATOR'] as Array<'ADMIN' | 'OPERATOR' | 'SUPERVISOR' | 'MANAGER' | 'AUDITOR'>,
  },
  hasAnyRole: (roles: string[]) => roles.includes('OPERATOR'),
}

vi.mock('../../auth/application/AuthProvider', () => ({
  useAuth: () => authState,
}))

function renderEventsPage(initialEntry: string) {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  })

  return render(
    <QueryClientProvider client={queryClient}>
      <ThemeProvider theme={appTheme}>
        <MemoryRouter initialEntries={[initialEntry]}>
          <Routes>
            <Route path="/events" element={<EventsPage />} />
            <Route path="/events/new" element={<EventsPage />} />
            <Route path="/events/:eventId" element={<EventsPage />} />
          </Routes>
        </MemoryRouter>
      </ThemeProvider>
    </QueryClientProvider>,
  )
}

describe('EventsPage', () => {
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
      size: 100,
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
      size: 100,
      number: 0,
    })

    vi.mocked(catalogApi.listReasons).mockResolvedValue({
      content: [
        {
          id: 'reason-1',
          code: 'REASON-01',
          name: 'Maintenance purge',
          description: 'Planned purge activity',
          status: 'ACTIVE',
          createdAt: '2026-04-01T10:00:00Z',
          updatedAt: '2026-04-09T10:00:00Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      size: 100,
      number: 0,
    })

    vi.mocked(eventsApi.listEvents).mockResolvedValue({
      content: [
        {
          id: 'event-1',
          unitId: 'unit-1',
          unitCode: 'UNIT-01',
          unitName: 'Compression Alpha',
          equipmentId: 'equipment-1',
          equipmentCode: 'EQ-01',
          equipmentName: 'Vent stack',
          reasonId: 'reason-1',
          reasonCode: 'REASON-01',
          reasonName: 'Maintenance purge',
          occurredAt: '2026-04-09T10:30:00Z',
          burnedVolume: 18.5,
          description: 'Routine maintenance venting',
          status: 'DRAFT',
          createdByUserId: 'operator-1',
          updatedByUserId: 'operator-1',
          submittedByUserId: null,
          submittedAt: null,
          createdAt: '2026-04-09T10:30:00Z',
          updatedAt: '2026-04-09T10:45:00Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      size: 10,
      number: 0,
    })

    vi.mocked(eventsApi.listEventAttachments).mockResolvedValue([])
    vi.mocked(workflowApi.getWorkflow).mockResolvedValue({
      workflowId: 'workflow-1',
      eventId: 'event-1',
      status: 'SUBMITTED',
      submissionCount: 1,
      lastActionAt: '2026-04-09T11:00:00Z',
      createdAt: '2026-04-09T11:00:00Z',
      updatedAt: '2026-04-09T11:00:00Z',
      decisions: [],
    })
  })

  it('validates required fields before event creation', async () => {
    renderEventsPage('/events/new')
    const user = userEvent.setup()

    await user.click(await screen.findByRole('button', { name: 'Create draft' }))

    expect(await screen.findByText('Select an operational unit.')).toBeInTheDocument()
    expect(screen.getByText('Select an equipment item.')).toBeInTheDocument()
    expect(screen.getByText('Select a flaring reason.')).toBeInTheDocument()
    expect(eventsApi.createEvent).not.toHaveBeenCalled()
  })

  it('shows attachment validation feedback before upload', async () => {
    vi.mocked(eventsApi.getEvent).mockResolvedValue({
      id: 'event-1',
      unitId: 'unit-1',
      unitCode: 'UNIT-01',
      unitName: 'Compression Alpha',
      equipmentId: 'equipment-1',
      equipmentCode: 'EQ-01',
      equipmentName: 'Vent stack',
      reasonId: 'reason-1',
      reasonCode: 'REASON-01',
      reasonName: 'Maintenance purge',
      occurredAt: '2026-04-09T10:30:00Z',
      burnedVolume: 18.5,
      description: 'Routine maintenance venting',
      status: 'DRAFT',
      createdByUserId: 'operator-1',
      updatedByUserId: 'operator-1',
      submittedByUserId: null,
      submittedAt: null,
      createdAt: '2026-04-09T10:30:00Z',
      updatedAt: '2026-04-09T10:45:00Z',
    })

    renderEventsPage('/events/event-1')

    await screen.findByRole('button', { name: 'Upload attachment' })
    const invalidFile = new File(['payload'], 'evidence.exe', { type: 'application/octet-stream' })
    fireEvent.change(await screen.findByTestId('attachment-input'), {
      target: { files: [invalidFile] },
    })

    await waitFor(() => {
      expect(screen.getAllByText(/Allowed file types: pdf, png, jpg, jpeg, xlsx, csv\./i).length).toBeGreaterThan(0)
    })
    expect(eventsApi.uploadEventAttachment).not.toHaveBeenCalled()
  })

  it('disables mutable actions for submitted events', async () => {
    vi.mocked(eventsApi.getEvent).mockResolvedValue({
      id: 'event-9',
      unitId: 'unit-1',
      unitCode: 'UNIT-01',
      unitName: 'Compression Alpha',
      equipmentId: 'equipment-1',
      equipmentCode: 'EQ-01',
      equipmentName: 'Vent stack',
      reasonId: 'reason-1',
      reasonCode: 'REASON-01',
      reasonName: 'Maintenance purge',
      occurredAt: '2026-04-09T10:30:00Z',
      burnedVolume: 18.5,
      description: 'Submitted event',
      status: 'SUBMITTED',
      createdByUserId: 'operator-1',
      updatedByUserId: 'operator-1',
      submittedByUserId: 'operator-1',
      submittedAt: '2026-04-09T11:00:00Z',
      createdAt: '2026-04-09T10:30:00Z',
      updatedAt: '2026-04-09T11:00:00Z',
    })
    vi.mocked(eventsApi.listEventAttachments).mockResolvedValue([
      {
        id: 'attachment-1',
        eventId: 'event-9',
        fileName: 'evidence.pdf',
        fileExtension: 'pdf',
        contentType: 'application/pdf',
        sizeBytes: 2048,
        versionNumber: 1,
        uploadedByUserId: 'operator-1',
        createdAt: '2026-04-09T10:40:00Z',
      },
    ])

    renderEventsPage('/events/event-9')

    expect(await screen.findByText('This event is currently read-only in the registration workspace.')).toBeInTheDocument()
    expect(screen.getByText('Attachments can only be added while the event stays in Draft or Sent Back.')).toBeInTheDocument()
    expect(await screen.findByText('evidence.pdf')).toBeInTheDocument()
  })

  it('submits an existing editable event', async () => {
    vi.mocked(eventsApi.getEvent).mockResolvedValue({
      id: 'event-1',
      unitId: 'unit-1',
      unitCode: 'UNIT-01',
      unitName: 'Compression Alpha',
      equipmentId: 'equipment-1',
      equipmentCode: 'EQ-01',
      equipmentName: 'Vent stack',
      reasonId: 'reason-1',
      reasonCode: 'REASON-01',
      reasonName: 'Maintenance purge',
      occurredAt: '2026-04-09T10:30:00Z',
      burnedVolume: 18.5,
      description: 'Routine maintenance venting',
      status: 'DRAFT',
      createdByUserId: 'operator-1',
      updatedByUserId: 'operator-1',
      submittedByUserId: null,
      submittedAt: null,
      createdAt: '2026-04-09T10:30:00Z',
      updatedAt: '2026-04-09T10:45:00Z',
    })
    vi.mocked(eventsApi.submitEvent).mockResolvedValue({
      id: 'event-1',
      unitId: 'unit-1',
      unitCode: 'UNIT-01',
      unitName: 'Compression Alpha',
      equipmentId: 'equipment-1',
      equipmentCode: 'EQ-01',
      equipmentName: 'Vent stack',
      reasonId: 'reason-1',
      reasonCode: 'REASON-01',
      reasonName: 'Maintenance purge',
      occurredAt: '2026-04-09T10:30:00Z',
      burnedVolume: 18.5,
      description: 'Routine maintenance venting',
      status: 'SUBMITTED',
      createdByUserId: 'operator-1',
      updatedByUserId: 'operator-1',
      submittedByUserId: 'operator-1',
      submittedAt: '2026-04-09T11:30:00Z',
      createdAt: '2026-04-09T10:30:00Z',
      updatedAt: '2026-04-09T11:30:00Z',
    })

    renderEventsPage('/events/event-1')
    const user = userEvent.setup()

  await user.click((await screen.findAllByRole('button', { name: 'Submit event' }))[0])

    await waitFor(() => {
      expect(eventsApi.submitEvent).toHaveBeenCalled()
      expect(vi.mocked(eventsApi.submitEvent).mock.calls[0]?.[0]).toBe('event-1')
    })
  })

  it('shows send-back guidance from workflow detail', async () => {
    vi.mocked(eventsApi.getEvent).mockResolvedValue({
      id: 'event-1',
      unitId: 'unit-1',
      unitCode: 'UNIT-01',
      unitName: 'Compression Alpha',
      equipmentId: 'equipment-1',
      equipmentCode: 'EQ-01',
      equipmentName: 'Vent stack',
      reasonId: 'reason-1',
      reasonCode: 'REASON-01',
      reasonName: 'Maintenance purge',
      occurredAt: '2026-04-09T10:30:00Z',
      burnedVolume: 18.5,
      description: 'Returned for correction',
      status: 'SENT_BACK',
      createdByUserId: 'operator-1',
      updatedByUserId: 'operator-1',
      submittedByUserId: 'operator-1',
      submittedAt: '2026-04-09T11:00:00Z',
      createdAt: '2026-04-09T10:30:00Z',
      updatedAt: '2026-04-09T11:10:00Z',
    })
    vi.mocked(workflowApi.getWorkflow).mockResolvedValue({
      workflowId: 'workflow-1',
      eventId: 'event-1',
      status: 'SENT_BACK',
      submissionCount: 2,
      lastActionAt: '2026-04-09T11:10:00Z',
      createdAt: '2026-04-09T11:00:00Z',
      updatedAt: '2026-04-09T11:10:00Z',
      decisions: [
        {
          id: 'decision-1',
          actionType: 'SENT_BACK',
          fromStatus: 'UNDER_REVIEW',
          toStatus: 'SENT_BACK',
          actorUserId: 'supervisor-1',
          actorDisplayName: 'Shift Supervisor',
          actorEmail: 'supervisor@dataflare.local',
          justification: 'Update the burned volume with the corrected measurement before resubmitting.',
          createdAt: '2026-04-09T11:10:00Z',
        },
      ],
    })

    renderEventsPage('/events/event-1')

    expect(await screen.findByText('Returned for corrections')).toBeInTheDocument()
    expect(await screen.findByText('Latest reviewer note')).toBeInTheDocument()
    expect((await screen.findAllByText('Update the burned volume with the corrected measurement before resubmitting.')).length).toBeGreaterThan(0)
  })

  it('warns before leaving a dirty event record', async () => {
    vi.mocked(eventsApi.getEvent).mockResolvedValue({
      id: 'event-1',
      unitId: 'unit-1',
      unitCode: 'UNIT-01',
      unitName: 'Compression Alpha',
      equipmentId: 'equipment-1',
      equipmentCode: 'EQ-01',
      equipmentName: 'Vent stack',
      reasonId: 'reason-1',
      reasonCode: 'REASON-01',
      reasonName: 'Maintenance purge',
      occurredAt: '2026-04-09T10:30:00Z',
      burnedVolume: 18.5,
      description: 'Routine maintenance venting',
      status: 'DRAFT',
      createdByUserId: 'operator-1',
      updatedByUserId: 'operator-1',
      submittedByUserId: null,
      submittedAt: null,
      createdAt: '2026-04-09T10:30:00Z',
      updatedAt: '2026-04-09T10:45:00Z',
    })

    renderEventsPage('/events/event-1')
    const user = userEvent.setup()

    const descriptionField = (await screen.findAllByLabelText('Operational description'))[0]
    await user.clear(descriptionField)
    await user.type(descriptionField, 'Updated draft narrative')
    await user.click((await screen.findAllByRole('button', { name: 'New draft' }))[0])

    expect(await screen.findByRole('dialog', { name: 'You have unsaved changes' })).toBeInTheDocument()
  })
})