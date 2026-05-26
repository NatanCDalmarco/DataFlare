import { useEffect, useMemo, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  Card,
  CardActionArea,
  CardContent,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
  LinearProgress,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useDeferredValue } from 'react'
import { listUnits } from '../../catalog/api/catalogApi'
import { useAuth } from '../../auth/application/AuthProvider'
import { getApiErrorMessage } from '../../../shared/api/apiError'
import { EmptyState } from '../../../shared/ui/EmptyState'
import { ListSkeleton } from '../../../shared/ui/ListSkeleton'
import { PageHeader } from '../../../shared/ui/PageHeader'
import { StatusChip, formatStatusLabel, getStatusChipColor } from '../../../shared/ui/StatusChip'
import {
  approveWorkflow,
  getWorkflow,
  listWorkflowInbox,
  rejectWorkflow,
  sendBackWorkflow,
  startWorkflowReview,
  type WorkflowDecision,
  type WorkflowStatus,
} from '../api/workflowApi'

const workflowStatuses: WorkflowStatus[] = ['SUBMITTED', 'UNDER_REVIEW', 'SENT_BACK', 'APPROVED', 'REJECTED']
const defaultStatuses: WorkflowStatus[] = ['SUBMITTED', 'UNDER_REVIEW']

type WorkflowActionName = 'review' | 'sendBack' | 'approve' | 'reject'

function formatDateTime(value: string | null) {
  if (!value) {
    return 'Not available'
  }

  return new Intl.DateTimeFormat('en-GB', {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(value))
}

function actionLabel(action: WorkflowActionName) {
  switch (action) {
    case 'review':
      return 'Start review'
    case 'sendBack':
      return 'Send back'
    case 'approve':
      return 'Approve event'
    case 'reject':
      return 'Reject event'
  }
}


export function WorkflowPage() {
  const queryClient = useQueryClient()
  const { hasAnyRole } = useAuth()
  const [page, setPage] = useState(0)
  const [unitId, setUnitId] = useState('')
  const [searchInput, setSearchInput] = useState('')
  const [selectedStatuses, setSelectedStatuses] = useState<WorkflowStatus[]>(defaultStatuses)
  const [selectedEventId, setSelectedEventId] = useState<string | null>(null)
  const [pendingAction, setPendingAction] = useState<WorkflowActionName | null>(null)
  const [justification, setJustification] = useState('')
  const deferredSearch = useDeferredValue(searchInput.trim())

  const unitsQuery = useQuery({
    queryKey: ['catalog', 'units', 'workflow'],
    queryFn: () => listUnits({ page: 0, size: 100, status: 'ACTIVE' }),
    staleTime: 60_000,
  })

  const inboxQuery = useQuery({
    queryKey: ['workflow', 'inbox', { page, unitId, search: deferredSearch, statuses: selectedStatuses }],
    queryFn: () =>
      listWorkflowInbox({
        page,
        size: 12,
        ...(unitId ? { unitId } : {}),
        ...(deferredSearch ? { search: deferredSearch } : {}),
        statuses: selectedStatuses,
      }),
  })

  const selectedItem = useMemo(
    () => inboxQuery.data?.content.find((item) => item.eventId === selectedEventId) ?? inboxQuery.data?.content[0] ?? null,
    [inboxQuery.data?.content, selectedEventId],
  )

  useEffect(() => {
    if (selectedItem && selectedItem.eventId !== selectedEventId) {
      setSelectedEventId(selectedItem.eventId)
    }
    if (!selectedItem && selectedEventId) {
      setSelectedEventId(null)
    }
  }, [selectedEventId, selectedItem])

  const workflowDetailQuery = useQuery({
    queryKey: ['workflow', 'detail', selectedItem?.eventId ?? 'none'],
    queryFn: () => getWorkflow(selectedItem!.eventId),
    enabled: Boolean(selectedItem?.eventId),
  })

  const actionMutation = useMutation({
    mutationFn: async ({ action, eventId, nextJustification }: { action: WorkflowActionName; eventId: string; nextJustification: string }) => {
      if (action === 'review') {
        return startWorkflowReview(eventId, nextJustification)
      }
      if (action === 'sendBack') {
        return sendBackWorkflow(eventId, nextJustification)
      }
      if (action === 'approve') {
        return approveWorkflow(eventId, nextJustification)
      }
      return rejectWorkflow(eventId, nextJustification)
    },
    onSuccess: async (_, variables) => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['workflow', 'inbox'] }),
        queryClient.invalidateQueries({ queryKey: ['workflow', 'detail', variables.eventId] }),
        queryClient.invalidateQueries({ queryKey: ['reports', 'events'] }),
      ])
      setPendingAction(null)
      setJustification('')
    },
  })

  const canStartReview = hasAnyRole(['SUPERVISOR', 'MANAGER']) && selectedItem?.workflowStatus === 'SUBMITTED'
  const canSendBack = hasAnyRole(['SUPERVISOR']) && selectedItem?.workflowStatus === 'UNDER_REVIEW'
  const canApproveReject = hasAnyRole(['MANAGER']) && selectedItem?.workflowStatus === 'UNDER_REVIEW'

  const detail = workflowDetailQuery.data
  const actionErrorMessage = actionMutation.isError
    ? getApiErrorMessage(actionMutation.error, 'Unable to complete the workflow action.')
    : null

  return (
    <Stack spacing={3}>
      <PageHeader
        eyebrow="Workflow"
        title="Review inbox"
        description="Supervisors and managers work from the same queue, with role-aware actions, decision history, and the event context needed to complete lifecycle transitions without leaving the workflow surface."
      />

      <Card>
        <CardContent>
          <Stack direction={{ xs: 'column', lg: 'row' }} spacing={2}>
            <TextField
              label="Search queue"
              value={searchInput}
              onChange={(event) => {
                setSearchInput(event.target.value)
                setPage(0)
              }}
              placeholder="Search by unit, equipment, reason, or description"
              fullWidth
            />
            <TextField
              select
              label="Operational unit"
              value={unitId}
              onChange={(event) => {
                setUnitId(event.target.value)
                setPage(0)
              }}
              sx={{ minWidth: { xs: '100%', lg: 240 } }}
            >
              <MenuItem value="">All units</MenuItem>
              {(unitsQuery.data?.content ?? []).map((unit) => (
                <MenuItem key={unit.id} value={unit.id}>
                  {unit.code} · {unit.name}
                </MenuItem>
              ))}
            </TextField>
          </Stack>

          <Stack direction="row" spacing={1} useFlexGap sx={{ mt: 2, flexWrap: 'wrap' }}>
            {workflowStatuses.map((status) => {
              const selected = selectedStatuses.includes(status)
              return (
                <StatusChip
                  key={status}
                  status={status}
                  variant={selected ? 'filled' : 'outlined'}
                  showIcon={selected}
                  sx={{ opacity: selected ? 1 : 0.82 }}
                  onClick={() => {
                    setSelectedStatuses((current) => {
                      const next = current.includes(status)
                        ? current.filter((item) => item !== status)
                        : [...current, status]
                      return next.length > 0 ? next : current
                    })
                    setPage(0)
                  }}
                />
              )
            })}
          </Stack>
        </CardContent>
      </Card>

      {inboxQuery.isError ? <Alert severity="error">{getApiErrorMessage(inboxQuery.error, 'Unable to load workflow items.')}</Alert> : null}
      {actionErrorMessage ? <Alert severity="error">{actionErrorMessage}</Alert> : null}

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', xl: 'minmax(360px, 0.95fr) minmax(0, 1.35fr)' }, gap: 2.5 }}>
        <Card sx={{ minHeight: 560 }}>
          <CardContent sx={{ p: 0 }}>
            {inboxQuery.isLoading ? <LinearProgress /> : null}
            {inboxQuery.isLoading ? <ListSkeleton rows={5} /> : <Stack divider={<Divider flexItem />}>
              {(inboxQuery.data?.content ?? []).map((item) => (
                <CardActionArea key={item.eventId} onClick={() => setSelectedEventId(item.eventId)}>
                  <Box
                    sx={{
                      px: 2.5,
                      py: 2,
                      backgroundColor: item.eventId === selectedItem?.eventId ? 'rgba(15, 118, 110, 0.08)' : 'transparent',
                    }}
                  >
                    <Stack spacing={1.2}>
                      <Stack direction="row" spacing={1} sx={{ alignItems: 'center', justifyContent: 'space-between' }}>
                        <Typography variant="h6">{item.unitCode} · {item.equipmentCode}</Typography>
                        <StatusChip status={item.workflowStatus} />
                      </Stack>
                      <Typography color="text.secondary">{item.description}</Typography>
                      <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
                        <Chip size="small" label={`Reason: ${item.reasonCode}`} />
                        <Chip size="small" label={`Evidence: ${item.attachmentCount}`} />
                        <Chip size="small" label={`Submissions: ${item.submissionCount}`} />
                      </Stack>
                      <Typography variant="body2" color="text.secondary">
                        Occurred {formatDateTime(item.occurredAt)}
                      </Typography>
                    </Stack>
                  </Box>
                </CardActionArea>
              ))}
            </Stack>}

            {!inboxQuery.isLoading && (inboxQuery.data?.content.length ?? 0) === 0 ? (
              <Box sx={{ p: 3 }}>
                <EmptyState
                  compact
                  title="No workflow items matched"
                  description="Try a broader search or re-enable one of the workflow states to bring more items back into the queue."
                />
              </Box>
            ) : null}

            <Stack direction="row" spacing={1.5} sx={{ p: 2.5, justifyContent: 'space-between', alignItems: 'center' }}>
              <Typography variant="body2" color="text.secondary">
                {inboxQuery.data?.totalElements ?? 0} queued items
              </Typography>
              <Stack direction="row" spacing={1}>
                <Button disabled={page === 0} onClick={() => setPage((current) => current - 1)}>
                  Previous
                </Button>
                <Button
                  disabled={!inboxQuery.data || page + 1 >= inboxQuery.data.totalPages}
                  onClick={() => setPage((current) => current + 1)}
                >
                  Next
                </Button>
              </Stack>
            </Stack>
          </CardContent>
        </Card>

        <Stack spacing={2.5}>
          <Card>
            <CardContent>
              {selectedItem ? (
                <Stack spacing={2}>
                  <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ justifyContent: 'space-between' }}>
                    <Box>
                      <Typography variant="h5">{selectedItem.unitName}</Typography>
                      <Typography color="text.secondary">
                        {selectedItem.equipmentCode} · {selectedItem.equipmentName}
                      </Typography>
                    </Box>
                    <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
                      <StatusChip status={selectedItem.eventStatus} prefix="Event" />
                      <StatusChip status={selectedItem.workflowStatus} prefix="Workflow" />
                    </Stack>
                  </Stack>

                  <Typography color="text.secondary">{selectedItem.description}</Typography>

                  <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(3, minmax(0, 1fr))' }, gap: 1.5 }}>
                    <Card variant="outlined"><CardContent><Typography variant="overline">Occurred</Typography><Typography>{formatDateTime(selectedItem.occurredAt)}</Typography></CardContent></Card>
                    <Card variant="outlined"><CardContent><Typography variant="overline">Burned volume</Typography><Typography>{selectedItem.burnedVolume.toFixed(3)} m³</Typography></CardContent></Card>
                    <Card variant="outlined"><CardContent><Typography variant="overline">Last workflow action</Typography><Typography>{formatDateTime(selectedItem.lastWorkflowActionAt)}</Typography></CardContent></Card>
                  </Box>

                  <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
                    <Button variant="contained" disabled={!canStartReview} onClick={() => setPendingAction('review')}>
                      Start review
                    </Button>
                    <Button variant="outlined" color="warning" disabled={!canSendBack} onClick={() => setPendingAction('sendBack')}>
                      Send back
                    </Button>
                    <Button variant="contained" color="success" disabled={!canApproveReject} onClick={() => setPendingAction('approve')}>
                      Approve event
                    </Button>
                    <Button variant="outlined" color="error" disabled={!canApproveReject} onClick={() => setPendingAction('reject')}>
                      Reject event
                    </Button>
                  </Stack>

                  {!canStartReview && !canSendBack && !canApproveReject ? (
                    <Alert severity="info">The current role can inspect this workflow, but no transition is available for the current state.</Alert>
                  ) : null}
                </Stack>
              ) : (
                <EmptyState
                  title="Select a workflow item"
                  description="Inspect event context, current workflow state, and the actions available to your role from the queue on the left."
                />
              )}
            </CardContent>
          </Card>

          <Card>
            <CardContent>
              <Stack spacing={2}>
                <Typography variant="h5">Decision history</Typography>
                {workflowDetailQuery.isLoading ? <LinearProgress /> : null}
                {detail?.decisions?.length ? (
                  detail.decisions.map((decision: WorkflowDecision) => (
                    <Box key={decision.id} sx={{ borderLeft: '3px solid rgba(15, 118, 110, 0.4)', pl: 2, py: 0.5 }}>
                      <Stack direction={{ xs: 'column', md: 'row' }} spacing={1} sx={{ justifyContent: 'space-between' }}>
                        <Typography variant="subtitle1">{formatStatusLabel(decision.actionType)}</Typography>
                        <Typography variant="body2" color="text.secondary">{formatDateTime(decision.createdAt)}</Typography>
                      </Stack>
                      <Typography variant="body2" color="text.secondary">
                        {decision.actorDisplayName} · {decision.actorEmail}
                      </Typography>
                      <Typography sx={{ mt: 0.75 }}>{decision.justification}</Typography>
                    </Box>
                  ))
                ) : workflowDetailQuery.isLoading ? (
                  <ListSkeleton rows={3} />
                ) : (
                  <EmptyState
                    compact
                    title="Decision history will appear here"
                    description="Select a workflow item to inspect the sequence of review, approval, send-back, or rejection actions."
                    align="left"
                  />
                )}
              </Stack>
            </CardContent>
          </Card>
        </Stack>
      </Box>

      <Dialog open={Boolean(pendingAction && selectedItem)} onClose={() => !actionMutation.isPending && setPendingAction(null)} fullWidth maxWidth="sm">
        <DialogTitle>{pendingAction ? actionLabel(pendingAction) : 'Workflow action'}</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ mt: 1 }}>
            <Typography color="text.secondary">
              Provide the justification that will be stored in workflow history for {selectedItem?.unitCode ?? 'the selected event'}.
            </Typography>
            <TextField
              label="Justification"
              value={justification}
              onChange={(event) => setJustification(event.target.value)}
              multiline
              minRows={4}
              required
              autoFocus
            />
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setPendingAction(null)} disabled={actionMutation.isPending}>Cancel</Button>
          <Button
            variant="contained"
            onClick={() => {
              if (!pendingAction || !selectedItem || !justification.trim()) {
                return
              }

              actionMutation.mutate({ action: pendingAction, eventId: selectedItem.eventId, nextJustification: justification.trim() })
            }}
            disabled={actionMutation.isPending || !justification.trim() || !selectedItem}
            color={pendingAction === 'approve' ? 'success' : pendingAction === 'reject' ? 'error' : getStatusChipColor(selectedItem?.workflowStatus) === 'warning' ? 'warning' : 'primary'}
          >
            {pendingAction ? actionLabel(pendingAction) : 'Confirm'}
          </Button>
        </DialogActions>
      </Dialog>
    </Stack>
  )
}