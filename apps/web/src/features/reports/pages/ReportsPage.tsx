import { useMemo, useState } from 'react'
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  LinearProgress,
  MenuItem,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  TableContainer,
  TextField,
  Typography,
} from '@mui/material'
import { useMutation, useQuery } from '@tanstack/react-query'
import { getApiErrorMessage } from '../../../shared/api/apiError'
import { listEquipment, listUnits } from '../../catalog/api/catalogApi'
import { EmptyState } from '../../../shared/ui/EmptyState'
import { PageHeader } from '../../../shared/ui/PageHeader'
import { StatusChip, formatStatusLabel } from '../../../shared/ui/StatusChip'
import { TableSkeletonRows } from '../../../shared/ui/TableSkeletonRows'
import {
  exportEventReportsCsv,
  exportEventReportsPdf,
  listEventReports,
  type EventReport,
  type EventReportStatus,
  type ListEventReportsParams,
} from '../api/reportsApi'

const reportStatuses: Array<EventReportStatus | 'ALL'> = ['ALL', 'SUBMITTED', 'UNDER_REVIEW', 'SENT_BACK', 'APPROVED', 'REJECTED']

function formatDateTime(value: string | null) {
  if (!value) {
    return 'Not available'
  }

  return new Intl.DateTimeFormat('en-GB', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(value))
}

function toIsoDateTime(value: string) {
  return value ? new Date(value).toISOString() : undefined
}

function downloadBlob(blob: Blob, fileName: string) {
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = fileName
  anchor.click()
  URL.revokeObjectURL(url)
}

export function ReportsPage() {
  const [page, setPage] = useState(0)
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')
  const [unitId, setUnitId] = useState('')
  const [equipmentId, setEquipmentId] = useState('')
  const [status, setStatus] = useState<EventReportStatus | 'ALL'>('ALL')
  const [minBurnedVolume, setMinBurnedVolume] = useState('')
  const [maxBurnedVolume, setMaxBurnedVolume] = useState('')

  const filters = useMemo<ListEventReportsParams>(
    () => ({
      page,
      size: 20,
      ...(from ? { from: toIsoDateTime(from) } : {}),
      ...(to ? { to: toIsoDateTime(to) } : {}),
      ...(unitId ? { unitId } : {}),
      ...(equipmentId ? { equipmentId } : {}),
      status,
      ...(minBurnedVolume ? { minBurnedVolume } : {}),
      ...(maxBurnedVolume ? { maxBurnedVolume } : {}),
    }),
    [equipmentId, from, maxBurnedVolume, minBurnedVolume, page, status, to, unitId],
  )

  const unitsQuery = useQuery({
    queryKey: ['catalog', 'units', 'reports'],
    queryFn: () => listUnits({ page: 0, size: 100, status: 'ACTIVE' }),
    staleTime: 60_000,
  })

  const equipmentQuery = useQuery({
    queryKey: ['catalog', 'equipment', 'reports', unitId],
    queryFn: () => listEquipment({ page: 0, size: 100, status: 'ACTIVE', ...(unitId ? { unitId } : {}) }),
    staleTime: 60_000,
  })

  const reportsQuery = useQuery({
    queryKey: ['reports', 'events', filters],
    queryFn: () => listEventReports(filters),
  })

  const exportCsvMutation = useMutation({
    mutationFn: async () => exportEventReportsCsv({ ...filters, page: 0, size: 5000 }),
    onSuccess: (blob) => downloadBlob(blob, 'dataflare-event-report.csv'),
  })

  const exportPdfMutation = useMutation({
    mutationFn: async () => exportEventReportsPdf({ ...filters, page: 0, size: 5000 }),
    onSuccess: (blob) => downloadBlob(blob, 'dataflare-event-report.pdf'),
  })

  const rows = reportsQuery.data?.content ?? []

  const activeFilterCount =
    Number(Boolean(from)) +
    Number(Boolean(to)) +
    Number(Boolean(unitId)) +
    Number(Boolean(equipmentId)) +
    Number(status !== 'ALL') +
    Number(Boolean(minBurnedVolume)) +
    Number(Boolean(maxBurnedVolume))

  const clearFilters = () => {
    setFrom('')
    setTo('')
    setUnitId('')
    setEquipmentId('')
    setStatus('ALL')
    setMinBurnedVolume('')
    setMaxBurnedVolume('')
    setPage(0)
  }

  return (
    <Stack spacing={3}>
      <PageHeader
        eyebrow="Reports"
        title="Reporting and exports"
        description="Managers and auditors can slice the reporting projection by time, unit, equipment, lifecycle, and burned volume, then export the current view to CSV or PDF without leaving the page."
      />

      <Card>
        <CardContent>
          <Box sx={{ display: 'grid', gridTemplateColumns: { xs: '1fr', md: 'repeat(3, minmax(0, 1fr))' }, gap: 2 }}>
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
            <TextField select label="Lifecycle" value={status} onChange={(event) => { setStatus(event.target.value as EventReportStatus | 'ALL'); setPage(0) }}>
              {reportStatuses.map((option) => (
                <MenuItem key={option} value={option}>
                  {option === 'ALL' ? 'All statuses' : formatStatusLabel(option)}
                </MenuItem>
              ))}
            </TextField>
            <TextField select label="Operational unit" value={unitId} onChange={(event) => { setUnitId(event.target.value); setEquipmentId(''); setPage(0) }}>
              <MenuItem value="">All units</MenuItem>
              {(unitsQuery.data?.content ?? []).map((unit) => (
                <MenuItem key={unit.id} value={unit.id}>{unit.code} · {unit.name}</MenuItem>
              ))}
            </TextField>
            <TextField select label="Equipment" value={equipmentId} onChange={(event) => { setEquipmentId(event.target.value); setPage(0) }}>
              <MenuItem value="">All equipment</MenuItem>
              {(equipmentQuery.data?.content ?? []).map((equipment) => (
                <MenuItem key={equipment.id} value={equipment.id}>{equipment.code} · {equipment.name}</MenuItem>
              ))}
            </TextField>
            <Box sx={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 2 }}>
              <TextField label="Min volume" value={minBurnedVolume} onChange={(event) => { setMinBurnedVolume(event.target.value); setPage(0) }} />
              <TextField label="Max volume" value={maxBurnedVolume} onChange={(event) => { setMaxBurnedVolume(event.target.value); setPage(0) }} />
            </Box>
          </Box>

          <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} sx={{ mt: 2, justifyContent: 'space-between' }}>
            <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
              <Chip label={`${reportsQuery.data?.totalElements ?? 0} matching rows`} />
              <Chip label={`${rows.length} loaded on this page`} />
              {activeFilterCount > 0 ? <Chip label={`${activeFilterCount} active filters`} color="primary" variant="outlined" /> : null}
            </Stack>
            <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap', justifyContent: 'flex-end' }}>
              {activeFilterCount > 0 ? (
                <Button variant="text" onClick={clearFilters}>
                  Clear filters
                </Button>
              ) : null}
              <Button variant="outlined" onClick={() => exportCsvMutation.mutate()} disabled={exportCsvMutation.isPending}>Export CSV</Button>
              <Button variant="contained" onClick={() => exportPdfMutation.mutate()} disabled={exportPdfMutation.isPending}>Export PDF</Button>
            </Stack>
          </Stack>
        </CardContent>
      </Card>

      {reportsQuery.isError ? <Alert severity="error">{getApiErrorMessage(reportsQuery.error, 'Unable to load reporting data.')}</Alert> : null}

      <Card>
        <CardContent>
          {reportsQuery.isLoading ? <LinearProgress sx={{ mb: 2 }} /> : null}
          {rows.length === 0 && !reportsQuery.isLoading ? (
            <EmptyState
              title="No reporting rows matched"
              description="Broaden the time range, remove one of the filters, or wait for more approved workflow activity to enter the reporting projection."
            />
          ) : (
            <TableContainer>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Event</TableCell>
                    <TableCell>Unit</TableCell>
                    <TableCell>Equipment</TableCell>
                    <TableCell>Occurred</TableCell>
                    <TableCell>Burned volume</TableCell>
                    <TableCell>Event status</TableCell>
                    <TableCell>Workflow</TableCell>
                    <TableCell>Evidence</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {reportsQuery.isLoading ? (
                    <TableSkeletonRows columnCount={8} rowCount={5} />
                  ) : rows.map((row: EventReport) => (
                    <TableRow key={row.eventId} hover>
                      <TableCell>
                        <Typography sx={{ fontWeight: 700 }}>{row.reasonCode}</Typography>
                        <Typography variant="body2" color="text.secondary">{row.description}</Typography>
                      </TableCell>
                      <TableCell>{row.unitCode}</TableCell>
                      <TableCell>{row.equipmentCode}</TableCell>
                      <TableCell>{formatDateTime(row.occurredAt)}</TableCell>
                      <TableCell>{row.burnedVolume.toFixed(3)} m³</TableCell>
                      <TableCell><StatusChip status={row.status} /></TableCell>
                      <TableCell><StatusChip status={row.workflowStatus} /></TableCell>
                      <TableCell>{row.attachmentCount}</TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </TableContainer>
          )}

          <Stack direction="row" spacing={1} sx={{ mt: 2, justifyContent: 'flex-end' }}>
            <Button disabled={page === 0} onClick={() => setPage((current) => current - 1)}>Previous</Button>
            <Button disabled={!reportsQuery.data || page + 1 >= reportsQuery.data.totalPages} onClick={() => setPage((current) => current + 1)}>Next</Button>
          </Stack>
        </CardContent>
      </Card>
    </Stack>
  )
}