import { Box, Button, Card, Stack, Typography } from '@mui/material'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useDeferredValue, useEffect, useMemo, useState } from 'react'
import { useForm } from 'react-hook-form'
import { useLocation, useNavigate, useParams } from 'react-router-dom'
import { listEquipment, listReasons, listUnits, type Equipment, type OperationalUnit, type Reason } from '../../catalog/api/catalogApi'
import { useAuth } from '../../auth/application/AuthProvider'
import {
  createEvent,
  getEvent,
  listEventAttachments,
  listEvents,
  submitEvent,
  updateEvent,
  uploadEventAttachment,
  type EventStatus,
  type EventUpsertInput,
} from '../api/eventsApi'
import { getWorkflow } from '../../workflow/api/workflowApi'
import { getApiErrorMessage } from '../../../shared/api/apiError'
import { PageHeader } from '../../../shared/ui/PageHeader'
import { EventAttachmentsSection } from '../components/EventAttachmentsSection'
import { EventFormSection } from '../components/EventFormSection'
import { EventsListPanel } from '../components/EventsListPanel'
import { EventWorkspaceHeader } from '../components/EventWorkspaceHeader'
import { UnsavedChangesDialog } from '../components/UnsavedChangesDialog'
import {
  emptyFormValues,
  eventFormSchema,
  includeCurrentOption,
  isEditableStatus,
  needsWorkflowContext,
  toEventFormValues,
  toEventUpsertInput,
  type EventFormValues,
  validateAttachment,
} from '../eventsWorkspace'

type PendingNavigation =
  | { type: 'existing'; eventId: string }
  | { type: 'new' }

type EventWorkspaceLayout = 'auto' | 'split' | 'stacked'

const EVENT_WORKSPACE_LAYOUT_KEY = 'dataflare.web-glass.events-layout'

const eventWorkspaceLayoutMeta: Record<EventWorkspaceLayout, { label: string; description: string }> = {
  auto: {
    label: 'Auto',
    description: 'Recommended. Keeps the event detail beside the list on regular laptop widths and stacks only when space is genuinely tight.',
  },
  split: {
    label: 'Split',
    description: 'Opens the detail panel beside the list earlier. Better for comparing records, but both columns get narrower on medium screens.',
  },
  stacked: {
    label: 'Stacked',
    description: 'Keeps the form and attachments full width below the list. Easier to read and edit, but it costs more scrolling.',
  },
}

function getStoredEventWorkspaceLayout(): EventWorkspaceLayout {
  if (typeof window === 'undefined') {
    return 'auto'
  }

  const storedValue = window.localStorage.getItem(EVENT_WORKSPACE_LAYOUT_KEY)

  return storedValue === 'split' || storedValue === 'stacked' || storedValue === 'auto'
    ? storedValue
    : 'auto'
}

export function EventsPage() {
  const queryClient = useQueryClient()
  const navigate = useNavigate()
  const location = useLocation()
  const { eventId } = useParams()
  const { hasAnyRole } = useAuth()
  const isCreateRoute = location.pathname.endsWith('/events/new')
  const selectedEventId = isCreateRoute ? null : eventId ?? null
  const canManageEvents = hasAnyRole(['ADMIN', 'OPERATOR'])
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState<EventStatus | 'ALL'>('ALL')
  const [page, setPage] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(10)
  const [attachmentFeedback, setAttachmentFeedback] = useState<string | null>(null)
  const [equipmentResetNotice, setEquipmentResetNotice] = useState<string | null>(null)
  const [uploadProgress, setUploadProgress] = useState<number | null>(null)
  const [pendingNavigation, setPendingNavigation] = useState<PendingNavigation | null>(null)
  const [workspaceLayout, setWorkspaceLayout] = useState<EventWorkspaceLayout>(getStoredEventWorkspaceLayout)
  const deferredSearch = useDeferredValue(search.trim())

  const form = useForm<EventFormValues>({
    resolver: zodResolver(eventFormSchema),
    defaultValues: emptyFormValues,
  })

  const selectedUnitId = form.watch('unitId')

  const eventsQuery = useQuery({
    queryKey: ['events', { deferredSearch, statusFilter, page, rowsPerPage }],
    queryFn: () => listEvents({ page, size: rowsPerPage, search: deferredSearch, status: statusFilter }),
    placeholderData: (previousData) => previousData,
  })

  const selectedEventQuery = useQuery({
    queryKey: ['events', 'detail', selectedEventId],
    queryFn: () => getEvent(selectedEventId as string),
    enabled: Boolean(selectedEventId),
  })

  const selectedEvent = selectedEventQuery.data ?? null
  const workflowDetailQuery = useQuery({
    queryKey: ['events', 'workflow-detail', selectedEventId, selectedEvent?.status ?? 'none'],
    queryFn: () => getWorkflow(selectedEventId as string),
    enabled: Boolean(selectedEventId && selectedEvent && needsWorkflowContext(selectedEvent.status)),
    retry: false,
  })

  const attachmentsQuery = useQuery({
    queryKey: ['events', 'attachments', selectedEventId],
    queryFn: () => listEventAttachments(selectedEventId as string),
    enabled: Boolean(selectedEventId),
  })

  const unitsQuery = useQuery({
    queryKey: ['catalog', 'units', 'event-form'],
    queryFn: () => listUnits({ page: 0, size: 100, status: 'ACTIVE' }),
  })

  const equipmentQuery = useQuery({
    queryKey: ['catalog', 'equipment', 'event-form', selectedUnitId || 'none'],
    queryFn: () => listEquipment({ page: 0, size: 100, status: 'ACTIVE', unitId: selectedUnitId || undefined }),
    enabled: Boolean(selectedUnitId),
  })

  const reasonsQuery = useQuery({
    queryKey: ['catalog', 'reasons', 'event-form'],
    queryFn: () => listReasons({ page: 0, size: 100, status: 'ACTIVE' }),
  })

  useEffect(() => {
    form.reset(toEventFormValues(selectedEventQuery.data ?? null))
    setAttachmentFeedback(null)
    setEquipmentResetNotice(null)
  }, [form, selectedEventQuery.data, selectedEventId])

  useEffect(() => {
    if (typeof window === 'undefined') {
      return
    }

    window.localStorage.setItem(EVENT_WORKSPACE_LAYOUT_KEY, workspaceLayout)
  }, [workspaceLayout])

  useEffect(() => {
    if (!form.formState.isDirty) {
      return undefined
    }

    const handleBeforeUnload = (event: BeforeUnloadEvent) => {
      event.preventDefault()
      event.returnValue = ''
    }

    window.addEventListener('beforeunload', handleBeforeUnload)
    return () => window.removeEventListener('beforeunload', handleBeforeUnload)
  }, [form.formState.isDirty])

  const createEventMutation = useMutation({
    mutationFn: createEvent,
    onSuccess: async (createdEvent) => {
      await queryClient.invalidateQueries({ queryKey: ['events'] })
      queryClient.setQueryData(['events', 'detail', createdEvent.id], createdEvent)
    },
  })

  const updateEventMutation = useMutation({
    mutationFn: ({ nextEventId, input }: { nextEventId: string; input: EventUpsertInput }) => updateEvent(nextEventId, input),
    onSuccess: async (updatedEvent) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['events'] }),
        queryClient.invalidateQueries({ queryKey: ['events', 'detail', updatedEvent.id] }),
      ])
      queryClient.setQueryData(['events', 'detail', updatedEvent.id], updatedEvent)
    },
  })

  const submitEventMutation = useMutation({
    mutationFn: submitEvent,
    onSuccess: async (submittedEvent) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['events'] }),
        queryClient.invalidateQueries({ queryKey: ['events', 'detail', submittedEvent.id] }),
        queryClient.invalidateQueries({ queryKey: ['events', 'workflow-detail', submittedEvent.id] }),
      ])
      queryClient.setQueryData(['events', 'detail', submittedEvent.id], submittedEvent)
    },
  })

  const uploadAttachmentMutation = useMutation({
    mutationFn: ({ nextEventId, file }: { nextEventId: string; file: File }) =>
      uploadEventAttachment(nextEventId, file, {
        onUploadProgress: (progress) => setUploadProgress(progress),
      }),
    onSuccess: async (_, variables) => {
      setAttachmentFeedback(null)
      setUploadProgress(null)
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['events', 'attachments', variables.nextEventId] }),
        queryClient.invalidateQueries({ queryKey: ['events'] }),
      ])
    },
    onError: async () => {
      setUploadProgress(null)
    },
  })

  const mutationErrorMessage = useMemo(() => {
    if (createEventMutation.isError) {
      return getApiErrorMessage(createEventMutation.error, 'Unable to create the event draft.')
    }

    if (updateEventMutation.isError) {
      return getApiErrorMessage(updateEventMutation.error, 'Unable to update the event.')
    }

    if (submitEventMutation.isError) {
      return getApiErrorMessage(submitEventMutation.error, 'Unable to submit the event.')
    }

    if (uploadAttachmentMutation.isError) {
      return getApiErrorMessage(uploadAttachmentMutation.error, 'Unable to upload the attachment.')
    }

    return null
  }, [createEventMutation.error, createEventMutation.isError, submitEventMutation.error, submitEventMutation.isError, updateEventMutation.error, updateEventMutation.isError, uploadAttachmentMutation.error, uploadAttachmentMutation.isError])

  const selectedEventIsEditable = selectedEvent ? isEditableStatus(selectedEvent.status) : true
  const canMutateSelectedEvent = canManageEvents && (!selectedEvent || selectedEventIsEditable)
  const currentUnitOption: OperationalUnit | null = selectedEvent
    ? {
        id: selectedEvent.unitId,
        code: selectedEvent.unitCode,
        name: selectedEvent.unitName,
        status: 'ACTIVE',
        createdAt: selectedEvent.createdAt,
        updatedAt: selectedEvent.updatedAt,
      }
    : null
  const currentEquipmentOption: Equipment | null = selectedEvent
    ? {
        id: selectedEvent.equipmentId,
        unitId: selectedEvent.unitId,
        unitCode: selectedEvent.unitCode,
        unitName: selectedEvent.unitName,
        code: selectedEvent.equipmentCode,
        name: selectedEvent.equipmentName,
        status: 'ACTIVE',
        createdAt: selectedEvent.createdAt,
        updatedAt: selectedEvent.updatedAt,
      }
    : null
  const currentReasonOption: Reason | null = selectedEvent
    ? {
        id: selectedEvent.reasonId,
        code: selectedEvent.reasonCode,
        name: selectedEvent.reasonName,
        description: selectedEvent.reasonName,
        status: 'ACTIVE',
        createdAt: selectedEvent.createdAt,
        updatedAt: selectedEvent.updatedAt,
      }
    : null
  const unitOptions = useMemo(() => includeCurrentOption(unitsQuery.data?.content ?? [], currentUnitOption), [currentUnitOption, unitsQuery.data?.content])
  const equipmentOptions = useMemo(() => includeCurrentOption(equipmentQuery.data?.content ?? [], currentEquipmentOption), [currentEquipmentOption, equipmentQuery.data?.content])
  const reasonOptions = useMemo(() => includeCurrentOption(reasonsQuery.data?.content ?? [], currentReasonOption), [currentReasonOption, reasonsQuery.data?.content])
  const eventRows = eventsQuery.data?.content ?? []
  const activeFilterCount = Number(Boolean(search.trim())) + Number(statusFilter !== 'ALL')
  const workspaceColumns = workspaceLayout === 'split'
    ? { xs: '1fr', md: 'minmax(320px, 0.88fr) minmax(0, 1.12fr)' }
    : workspaceLayout === 'stacked'
      ? '1fr'
      : { xs: '1fr', lg: 'minmax(340px, 0.92fr) minmax(0, 1.08fr)' }

  const completeNavigation = (nextNavigation: PendingNavigation) => {
    if (nextNavigation.type === 'new') {
      form.reset(emptyFormValues)
      void navigate('/events/new')
      return
    }

    void navigate(`/events/${nextNavigation.eventId}`)
  }

  const requestNavigation = (nextNavigation: PendingNavigation) => {
    if (form.formState.isDirty) {
      setPendingNavigation(nextNavigation)
      return
    }

    completeNavigation(nextNavigation)
  }

  const handleSelectEvent = (nextEventId: string) => {
    requestNavigation({ type: 'existing', eventId: nextEventId })
  }

  const handleCreateNew = () => {
    requestNavigation({ type: 'new' })
  }

  const handleSubmitForm = form.handleSubmit(async (values) => {
    const payload = toEventUpsertInput(values)

    if (isCreateRoute) {
      const createdEvent = await createEventMutation.mutateAsync(payload)
      form.reset(toEventFormValues(createdEvent))
      void navigate(`/events/${createdEvent.id}`)
      return
    }

    if (selectedEventId) {
      const updatedEvent = await updateEventMutation.mutateAsync({ nextEventId: selectedEventId, input: payload })
      form.reset(toEventFormValues(updatedEvent))
    }
  })

  const handleSubmitEvent = async () => {
    if (!selectedEventId || form.formState.isDirty) {
      return
    }

    const submittedEvent = await submitEventMutation.mutateAsync(selectedEventId)
    form.reset(toEventFormValues(submittedEvent))
  }

  const handleSaveAndContinue = async () => {
    const nextNavigation = pendingNavigation

    if (!nextNavigation) {
      return
    }

    const saveForm = form.handleSubmit(async (values) => {
      const payload = toEventUpsertInput(values)

      if (isCreateRoute) {
        await createEventMutation.mutateAsync(payload)
      } else if (selectedEventId) {
        const updatedEvent = await updateEventMutation.mutateAsync({ nextEventId: selectedEventId, input: payload })
        form.reset(toEventFormValues(updatedEvent))
      }

      setPendingNavigation(null)
      completeNavigation(nextNavigation)
    })

    await saveForm()
  }

  const handleDiscardAndContinue = () => {
    const nextNavigation = pendingNavigation

    if (!nextNavigation) {
      return
    }

    setPendingNavigation(null)
    completeNavigation(nextNavigation)
  }

  const handleUnitChange = (nextUnitId: string) => {
    const currentEquipmentId = form.getValues('equipmentId')

    form.setValue('unitId', nextUnitId, { shouldDirty: true, shouldValidate: true })

    if (currentEquipmentId) {
      form.setValue('equipmentId', '', { shouldDirty: true, shouldValidate: true })
      setEquipmentResetNotice('Equipment was cleared because changing the unit can change which equipment is valid for this event.')
    }
  }

  const handleAttachmentChange = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0]
    event.target.value = ''

    if (!file || !selectedEventId) {
      return
    }

    const validationMessage = validateAttachment(file)

    if (validationMessage) {
      setAttachmentFeedback(validationMessage)
      return
    }

    setAttachmentFeedback(null)
    setUploadProgress(0)
    await uploadAttachmentMutation.mutateAsync({ nextEventId: selectedEventId, file })
  }

  return (
    <>
      <Stack spacing={3}>
      <PageHeader
        eyebrow="Events"
        title="Flaring event workspace"
        description="Register events, attach evidence, and submit drafts."
      />

      <Box className="content-panel" sx={{ borderRadius: '24px', p: { xs: 1.25, md: 1.5 } }}>
        <Stack direction={{ xs: 'column', lg: 'row' }} spacing={1.5} sx={{ justifyContent: 'space-between', alignItems: { lg: 'center' } }}>
          <Stack spacing={0.35}>
            <Typography variant="subtitle2">Event workspace layout</Typography>
            <Typography variant="body2" color="text.secondary">
              {eventWorkspaceLayoutMeta[workspaceLayout].description}
            </Typography>
          </Stack>

          <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
            {(Object.keys(eventWorkspaceLayoutMeta) as EventWorkspaceLayout[]).map((layoutOption) => (
              <Button
                key={layoutOption}
                variant={workspaceLayout === layoutOption ? 'contained' : 'outlined'}
                size="small"
                onClick={() => setWorkspaceLayout(layoutOption)}
              >
                {eventWorkspaceLayoutMeta[layoutOption].label}
              </Button>
            ))}
          </Stack>
        </Stack>
      </Box>

      <Box sx={{ display: 'grid', gridTemplateColumns: workspaceColumns, gap: 3, alignItems: 'start' }}>
        <Card sx={{ width: '100%', minWidth: 0 }}>
          <EventsListPanel
            search={search}
            statusFilter={statusFilter}
            activeFilterCount={activeFilterCount}
            selectedEventId={selectedEventId}
            events={eventRows}
            totalElements={eventsQuery.data?.totalElements ?? 0}
            page={page}
            rowsPerPage={rowsPerPage}
            isLoading={eventsQuery.isLoading}
            errorMessage={eventsQuery.isError ? getApiErrorMessage(eventsQuery.error, 'Unable to load events.') : null}
            onSearchChange={(value) => {
              setSearch(value)
              setPage(0)
            }}
            onStatusFilterChange={(value) => {
              setStatusFilter(value)
              setPage(0)
            }}
            onClearFilters={() => {
              setSearch('')
              setStatusFilter('ALL')
              setPage(0)
            }}
            onCreateNew={handleCreateNew}
            onSelectEvent={handleSelectEvent}
            onPageChange={setPage}
            onRowsPerPageChange={(nextRowsPerPage) => {
              setRowsPerPage(nextRowsPerPage)
              setPage(0)
            }}
          />
        </Card>

        <Stack spacing={3} sx={{ flex: 1, width: '100%' }}>
          <Card>
            <EventWorkspaceHeader
              event={selectedEvent}
              isCreateRoute={isCreateRoute}
              isLoading={selectedEventQuery.isLoading}
              isEditable={selectedEventIsEditable}
              workflowDetail={workflowDetailQuery.data ?? null}
              workflowIsLoading={workflowDetailQuery.isLoading}
            />
          </Card>

          {(isCreateRoute || selectedEvent) && !selectedEventQuery.isLoading ? (
            <Card>
              <EventFormSection
                form={form}
                isCreateRoute={isCreateRoute}
                selectedEvent={selectedEvent}
                canMutateSelectedEvent={canMutateSelectedEvent}
                unitOptions={unitOptions}
                equipmentOptions={equipmentOptions}
                reasonOptions={reasonOptions}
                unitsLoading={unitsQuery.isLoading}
                equipmentLoading={equipmentQuery.isLoading}
                reasonsLoading={reasonsQuery.isLoading}
                equipmentResetNotice={equipmentResetNotice}
                onDismissEquipmentResetNotice={() => setEquipmentResetNotice(null)}
                onUnitChange={handleUnitChange}
                onSubmitForm={handleSubmitForm}
                onSubmitEvent={handleSubmitEvent}
                mutationErrorMessage={mutationErrorMessage}
                createPending={createEventMutation.isPending}
                updatePending={updateEventMutation.isPending}
                submitPending={submitEventMutation.isPending}
              />
            </Card>
          ) : null}

          {!isCreateRoute && selectedEventId ? (
            <Card>
              <EventAttachmentsSection
                attachments={attachmentsQuery.data}
                isLoading={attachmentsQuery.isLoading}
                errorMessage={attachmentsQuery.isError ? getApiErrorMessage(attachmentsQuery.error, 'Unable to load attachments.') : null}
                canMutateSelectedEvent={canMutateSelectedEvent}
                attachmentFeedback={attachmentFeedback}
                uploadPending={uploadAttachmentMutation.isPending}
                uploadProgress={uploadProgress}
                onAttachmentChange={(inputEvent) => void handleAttachmentChange(inputEvent)}
              />
            </Card>
          ) : null}
        </Stack>
      </Box>
      </Stack>

      <UnsavedChangesDialog
        open={Boolean(pendingNavigation)}
        isSaving={createEventMutation.isPending || updateEventMutation.isPending}
        onClose={() => setPendingNavigation(null)}
        onDiscard={handleDiscardAndContinue}
        onSave={() => void handleSaveAndContinue()}
      />
    </>
  )
}