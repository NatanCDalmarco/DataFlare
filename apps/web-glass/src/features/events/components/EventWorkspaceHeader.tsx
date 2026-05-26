import CheckCircleRounded from '@mui/icons-material/CheckCircleRounded'
import EditRounded from '@mui/icons-material/EditRounded'
import HistoryRounded from '@mui/icons-material/HistoryRounded'
import RuleFolderRounded from '@mui/icons-material/RuleFolderRounded'
import { Alert, AlertTitle, CardContent, Chip, Skeleton, Stack, Typography } from '@mui/material'
import type { FlaringEvent } from '../api/eventsApi'
import type { WorkflowDetail } from '../../workflow/api/workflowApi'
import { EmptyState } from '../../../shared/ui/EmptyState'
import { ListSkeleton } from '../../../shared/ui/ListSkeleton'
import { StatusChip } from '../../../shared/ui/StatusChip'
import { formatDateTime } from '../eventsWorkspace'

type EventWorkspaceHeaderProps = {
  event: FlaringEvent | null
  isCreateRoute: boolean
  isLoading: boolean
  isEditable: boolean
  workflowDetail: WorkflowDetail | null
  workflowIsLoading: boolean
}

function getLatestSendBackJustification(workflowDetail: WorkflowDetail | null) {
  if (!workflowDetail?.decisions?.length) {
    return null
  }

  return [...workflowDetail.decisions].reverse().find((decision) => decision.actionType === 'SENT_BACK') ?? null
}

function getStatusMessage(event: FlaringEvent, workflowDetail: WorkflowDetail | null) {
  const latestSendBackDecision = getLatestSendBackJustification(workflowDetail)

  switch (event.status) {
    case 'DRAFT':
      return {
        severity: 'info' as const,
        title: 'Draft is still open',
        description: 'Complete the record, add supporting evidence if needed, and submit it when the draft is ready for review.',
      }
    case 'SENT_BACK':
      return {
        severity: 'warning' as const,
        title: 'Returned for corrections',
        description:
          latestSendBackDecision?.justification ??
          'A reviewer returned this event for corrections. Update the record, add any missing evidence, and submit it again once the draft is complete.',
      }
    case 'SUBMITTED':
      return {
        severity: 'info' as const,
        title: 'Submitted and waiting for review',
        description: 'The registration workspace is now read-only while the event waits for workflow review.',
      }
    case 'UNDER_REVIEW':
      return {
        severity: 'info' as const,
        title: 'Review is in progress',
        description: 'A reviewer is currently working on this event. Registration fields stay locked until the workflow reaches a final outcome or sends it back.',
      }
    case 'APPROVED':
      return {
        severity: 'success' as const,
        title: 'Approved',
        description: 'This event has completed review successfully. The record now serves as a read-only operational reference.',
      }
    case 'REJECTED':
      return {
        severity: 'error' as const,
        title: 'Rejected',
        description: 'This event reached a final rejected state in workflow. The record remains available for reference but cannot be edited here.',
      }
  }
}

export function EventWorkspaceHeader({ event, isCreateRoute, isLoading, isEditable, workflowDetail, workflowIsLoading }: EventWorkspaceHeaderProps) {
  if (isLoading) {
    return (
      <CardContent>
        <ListSkeleton rows={3} />
      </CardContent>
    )
  }

  if (isCreateRoute) {
    return (
      <CardContent>
        <Stack spacing={2.5}>
          <Stack spacing={1}>
            <Typography variant="h5">Create event draft</Typography>
            <Typography color="text.secondary">
              Start with the operational record, then add evidence and submit the draft for workflow once the event is complete.
            </Typography>
          </Stack>
          <Alert severity="info" icon={<EditRounded fontSize="inherit" />}>
            <AlertTitle>Draft-first workflow</AlertTitle>
            Drafts stay editable until you submit them. Submission locks the record and hands it off to workflow review.
          </Alert>
          <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
            <Chip icon={<RuleFolderRounded />} label="Registration before review" variant="outlined" />
            <Chip icon={<CheckCircleRounded />} label="Evidence can be added before submission" variant="outlined" />
          </Stack>
        </Stack>
      </CardContent>
    )
  }

  if (!event) {
    return (
      <CardContent>
        <EmptyState
          title="Select an event or start a draft"
          description="Choose an event from the list to inspect its record, or create a new draft to register a fresh flaring occurrence."
          align="left"
        />
      </CardContent>
    )
  }

  const statusMessage = getStatusMessage(event, workflowDetail)
  const latestSendBackDecision = getLatestSendBackJustification(workflowDetail)

  return (
    <CardContent>
      <Stack spacing={2.5}>
        <Stack direction={{ xs: 'column', lg: 'row' }} spacing={2} sx={{ justifyContent: 'space-between', alignItems: { lg: 'flex-start' } }}>
          <Stack spacing={1}>
            <Typography variant="h5">Event workspace</Typography>
            <Typography color="text.secondary">
              {event.unitCode} · {event.equipmentCode} · {event.reasonCode}
            </Typography>
            <Typography color="text.secondary">
              Occurred {formatDateTime(event.occurredAt)}
            </Typography>
          </Stack>
          <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
            <StatusChip status={event.status} />
            <Chip label={isEditable ? 'Editable in registration' : 'Read-only in registration'} variant="outlined" />
            {workflowIsLoading ? <Skeleton variant="rounded" width={130} height={32} /> : null}
            {workflowDetail ? <Chip icon={<HistoryRounded />} label={`Submissions: ${workflowDetail.submissionCount}`} variant="outlined" /> : null}
          </Stack>
        </Stack>

        <Alert severity={statusMessage.severity}>
          <AlertTitle>{statusMessage.title}</AlertTitle>
          {statusMessage.description}
        </Alert>

        {event.status === 'SENT_BACK' && latestSendBackDecision?.justification ? (
          <Alert severity="warning" variant="outlined">
            <AlertTitle>Latest reviewer note</AlertTitle>
            {latestSendBackDecision.justification}
          </Alert>
        ) : null}

        <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
          <Chip label={`Created ${formatDateTime(event.createdAt)}`} variant="outlined" />
          <Chip label={`Updated ${formatDateTime(event.updatedAt)}`} variant="outlined" />
          <Chip label={`Submitted ${formatDateTime(event.submittedAt)}`} variant="outlined" />
          {workflowDetail?.lastActionAt ? <Chip label={`Last workflow action ${formatDateTime(workflowDetail.lastActionAt)}`} variant="outlined" /> : null}
        </Stack>
      </Stack>
    </CardContent>
  )
}