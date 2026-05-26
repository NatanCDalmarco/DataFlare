import { useEffect, useMemo, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  Card,
  CardActionArea,
  CardContent,
  LinearProgress,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import { useQuery } from '@tanstack/react-query'
import { getApiErrorMessage } from '../../../shared/api/apiError'
import { EmptyState } from '../../../shared/ui/EmptyState'
import { ListSkeleton } from '../../../shared/ui/ListSkeleton'
import { PageHeader } from '../../../shared/ui/PageHeader'
import { formatStatusLabel } from '../../../shared/ui/StatusChip'
import {
  listAuditRecords,
  type AuditActionType,
  type AuditAggregateType,
  type AuditRecord,
  type AuditSourceModule,
} from '../api/auditApi'

const aggregateOptions: Array<AuditAggregateType | 'ALL'> = ['ALL', 'EVENT', 'ATTACHMENT', 'WORKFLOW']
const sourceOptions: Array<AuditSourceModule | 'ALL'> = ['ALL', 'EVENT', 'WORKFLOW']
const actionOptions: Array<AuditActionType | 'ALL'> = [
  'ALL',
  'EVENT_CREATED',
  'EVENT_UPDATED',
  'EVENT_SUBMITTED',
  'ATTACHMENT_REGISTERED',
  'WORKFLOW_REVIEW_STARTED',
  'WORKFLOW_SENT_BACK',
  'WORKFLOW_APPROVED',
  'WORKFLOW_REJECTED',
]

function formatDateTime(value: string) {
  return new Intl.DateTimeFormat('en-GB', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(value))
}

function toIsoDateTime(value: string) {
  return value ? new Date(value).toISOString() : undefined
}

export function AuditPage() {
  const [page, setPage] = useState(0)
  const [aggregateType, setAggregateType] = useState<AuditAggregateType | 'ALL'>('ALL')
  const [aggregateId, setAggregateId] = useState('')
  const [actorUserId, setActorUserId] = useState('')
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')
  const [sourceModule, setSourceModule] = useState<AuditSourceModule | 'ALL'>('ALL')
  const [actionType, setActionType] = useState<AuditActionType | 'ALL'>('ALL')
  const [selectedRecordId, setSelectedRecordId] = useState<string | null>(null)

  const filters = useMemo(
    () => ({
      page,
      size: 20,
      aggregateType,
      ...(aggregateId ? { aggregateId } : {}),
      ...(actorUserId ? { actorUserId } : {}),
      ...(from ? { from: toIsoDateTime(from) } : {}),
      ...(to ? { to: toIsoDateTime(to) } : {}),
      sourceModule,
      actionType,
    }),
    [actionType, actorUserId, aggregateId, aggregateType, from, page, sourceModule, to],
  )

  const auditQuery = useQuery({
    queryKey: ['audit', 'records', filters],
    queryFn: () => listAuditRecords(filters),
    placeholderData: (previousData) => previousData,
  })

  const activeFilterCount =
    Number(aggregateType !== 'ALL') +
    Number(Boolean(aggregateId.trim())) +
    Number(Boolean(actorUserId.trim())) +
    Number(Boolean(from)) +
    Number(Boolean(to)) +
    Number(sourceModule !== 'ALL') +
    Number(actionType !== 'ALL')

  const selectedRecord = useMemo(
    () => auditQuery.data?.content.find((record) => record.id === selectedRecordId) ?? auditQuery.data?.content[0] ?? null,
    [auditQuery.data?.content, selectedRecordId],
  )

  useEffect(() => {
    if (selectedRecord && selectedRecord.id !== selectedRecordId) {
      setSelectedRecordId(selectedRecord.id)
    }
    if (!selectedRecord && selectedRecordId) {
      setSelectedRecordId(null)
    }
  }, [selectedRecord, selectedRecordId])

  const clearFilters = () => {
    setAggregateType('ALL')
    setAggregateId('')
    setActorUserId('')
    setFrom('')
    setTo('')
    setSourceModule('ALL')
    setActionType('ALL')
    setPage(0)
  }

  return (
    <Stack spacing={3}>
      <PageHeader
        eyebrow="Audit"
        title="Traceability workspace"
        description="Audit and admin roles can filter actor activity, correlation identifiers, aggregate timelines, and raw payload evidence from the recorded event and workflow history."
      />

      <Card>
        <CardContent>
          <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(4, minmax(0, 1fr))' }, gap: 2 }}>
            <TextField select label="Aggregate type" value={aggregateType} onChange={(event) => { setAggregateType(event.target.value as AuditAggregateType | 'ALL'); setPage(0) }}>
              {aggregateOptions.map((option) => (
                <MenuItem key={option} value={option}>{option === 'ALL' ? 'All aggregates' : formatStatusLabel(option)}</MenuItem>
              ))}
            </TextField>
            <TextField label="Aggregate id" value={aggregateId} onChange={(event) => { setAggregateId(event.target.value); setPage(0) }} />
            <TextField label="Actor user id" value={actorUserId} onChange={(event) => { setActorUserId(event.target.value); setPage(0) }} />
            <TextField select label="Source module" value={sourceModule} onChange={(event) => { setSourceModule(event.target.value as AuditSourceModule | 'ALL'); setPage(0) }}>
              {sourceOptions.map((option) => (
                <MenuItem key={option} value={option}>{option === 'ALL' ? 'All modules' : formatStatusLabel(option)}</MenuItem>
              ))}
            </TextField>
            <TextField
              label="From"
              type="datetime-local"
              value={from}
              onChange={(event) => { setFrom(event.target.value); setPage(0) }}
              slotProps={{ inputLabel: { shrink: true } }}
            />
            <TextField
              label="To"
              type="datetime-local"
              value={to}
              onChange={(event) => { setTo(event.target.value); setPage(0) }}
              slotProps={{ inputLabel: { shrink: true } }}
            />
            <TextField select label="Action" value={actionType} onChange={(event) => { setActionType(event.target.value as AuditActionType | 'ALL'); setPage(0) }}>
              {actionOptions.map((option) => (
                <MenuItem key={option} value={option}>{option === 'ALL' ? 'All actions' : formatStatusLabel(option)}</MenuItem>
              ))}
            </TextField>
          </Box>

          <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} sx={{ mt: 2, justifyContent: 'space-between', alignItems: { md: 'center' } }}>
            <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
              <Button variant="outlined" disabled>
                {auditQuery.data?.totalElements ?? 0} matching records
              </Button>
              {activeFilterCount > 0 ? <Button variant="outlined" color="secondary" disabled>{activeFilterCount} active filters</Button> : null}
            </Stack>
            {activeFilterCount > 0 ? (
              <Button variant="text" onClick={clearFilters}>
                Clear filters
              </Button>
            ) : null}
          </Stack>
        </CardContent>
      </Card>

      {auditQuery.isError ? <Alert severity="error">{getApiErrorMessage(auditQuery.error, 'Unable to load audit records.')}</Alert> : null}

      <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', xl: 'minmax(360px, 0.95fr) minmax(0, 1.35fr)' }, gap: 2.5 }}>
        <Card>
          <CardContent sx={{ p: 0 }}>
            {auditQuery.isLoading ? <LinearProgress /> : null}
            {auditQuery.isLoading ? <ListSkeleton rows={5} /> : <Stack>
              {(auditQuery.data?.content ?? []).map((record: AuditRecord) => (
                <CardActionArea key={record.id} onClick={() => setSelectedRecordId(record.id)}>
                  <Box
                    sx={{
                      px: 2.5,
                      py: 2,
                      borderBottom: '1px solid rgba(17, 38, 34, 0.08)',
                      backgroundColor: record.id === selectedRecord?.id ? 'rgba(15, 118, 110, 0.08)' : 'transparent',
                    }}
                  >
                    <Typography variant="subtitle1">{formatStatusLabel(record.actionType)}</Typography>
                    <Typography variant="body2" color="text.secondary">{record.actorDisplayName} · {record.actorEmail}</Typography>
                    <Typography variant="body2" color="text.secondary">{formatStatusLabel(record.aggregateType)} · {formatDateTime(record.occurredAt)}</Typography>
                  </Box>
                </CardActionArea>
              ))}
            </Stack>}
            {(auditQuery.data?.content.length ?? 0) === 0 && !auditQuery.isLoading ? (
              <Box sx={{ p: 3 }}>
                <EmptyState
                  compact
                  title="No audit records matched"
                  description="Broaden the filters or clear them to inspect a wider activity history across events, workflow actions, and attachments."
                />
              </Box>
            ) : null}
            <Stack direction="row" spacing={1} sx={{ p: 2.5, justifyContent: 'flex-end' }}>
              <Button disabled={page === 0} onClick={() => setPage((current) => current - 1)}>Previous</Button>
              <Button disabled={!auditQuery.data || page + 1 >= auditQuery.data.totalPages} onClick={() => setPage((current) => current + 1)}>Next</Button>
            </Stack>
          </CardContent>
        </Card>

        <Card>
          <CardContent>
            {selectedRecord ? (
              <Stack spacing={2}>
                <Typography variant="h5">Audit detail</Typography>
                <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(2, minmax(0, 1fr))' }, gap: 1.5 }}>
                  <Card variant="outlined"><CardContent><Typography variant="overline">Action</Typography><Typography>{formatStatusLabel(selectedRecord.actionType)}</Typography></CardContent></Card>
                  <Card variant="outlined"><CardContent><Typography variant="overline">Aggregate</Typography><Typography>{formatStatusLabel(selectedRecord.aggregateType)}</Typography></CardContent></Card>
                  <Card variant="outlined"><CardContent><Typography variant="overline">Actor</Typography><Typography>{selectedRecord.actorDisplayName}</Typography></CardContent></Card>
                  <Card variant="outlined"><CardContent><Typography variant="overline">Correlation id</Typography><Typography>{selectedRecord.correlationId ?? 'Not available'}</Typography></CardContent></Card>
                </Box>
                <Typography color="text.secondary">Occurred {formatDateTime(selectedRecord.occurredAt)} · Recorded {formatDateTime(selectedRecord.recordedAt)}</Typography>
                <Box sx={{ p: 2, borderRadius: 3, bgcolor: 'rgba(17, 38, 34, 0.04)', overflowX: 'auto' }}>
                  <Typography component="pre" sx={{ m: 0, fontSize: 13, whiteSpace: 'pre-wrap' }}>
                    {JSON.stringify(selectedRecord.payload, null, 2)}
                  </Typography>
                </Box>
              </Stack>
            ) : (
              <EmptyState
                title="Select an audit record"
                description="Choose a record from the left to inspect payload details, actor identity, timestamps, and correlation context without leaving the page."
              />
            )}
          </CardContent>
        </Card>
      </Box>
    </Stack>
  )
}