import AddRounded from '@mui/icons-material/AddRounded'
import SearchRounded from '@mui/icons-material/SearchRounded'
import {
  Alert,
  Button,
  CardContent,
  Chip,
  InputAdornment,
  MenuItem,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  TextField,
  Typography,
} from '@mui/material'
import type { EventStatus, FlaringEvent } from '../api/eventsApi'
import { EmptyState } from '../../../shared/ui/EmptyState'
import { StatusChip, formatStatusLabel } from '../../../shared/ui/StatusChip'
import { TableSkeletonRows } from '../../../shared/ui/TableSkeletonRows'
import { eventStatusFilters } from '../eventsWorkspace'

type EventsListPanelProps = {
  search: string
  statusFilter: EventStatus | 'ALL'
  activeFilterCount: number
  selectedEventId: string | null
  events: FlaringEvent[]
  totalElements: number
  page: number
  rowsPerPage: number
  isLoading: boolean
  errorMessage: string | null
  onSearchChange: (value: string) => void
  onStatusFilterChange: (value: EventStatus | 'ALL') => void
  onClearFilters: () => void
  onCreateNew: () => void
  onSelectEvent: (eventId: string) => void
  onPageChange: (page: number) => void
  onRowsPerPageChange: (rowsPerPage: number) => void
}

export function EventsListPanel({
  search,
  statusFilter,
  activeFilterCount,
  selectedEventId,
  events,
  totalElements,
  page,
  rowsPerPage,
  isLoading,
  errorMessage,
  onSearchChange,
  onStatusFilterChange,
  onClearFilters,
  onCreateNew,
  onSelectEvent,
  onPageChange,
  onRowsPerPageChange,
}: EventsListPanelProps) {
  return (
    <CardContent>
      <Stack spacing={2.5}>
        <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ justifyContent: 'space-between' }}>
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} useFlexGap sx={{ flex: 1, flexWrap: { md: 'wrap' } }}>
            <TextField
              value={search}
              onChange={(inputEvent) => onSearchChange(inputEvent.target.value)}
              label="Search events"
              placeholder="Description text"
              slotProps={{
                input: {
                  startAdornment: (
                    <InputAdornment position="start">
                      <SearchRounded fontSize="small" />
                    </InputAdornment>
                  ),
                },
              }}
              sx={{ flex: { md: '1 1 260px' } }}
            />
            <TextField
              select
              label="Status"
              value={statusFilter}
              onChange={(inputEvent) => onStatusFilterChange(inputEvent.target.value as EventStatus | 'ALL')}
              sx={{ flex: { md: '1 1 180px', lg: '0 1 180px' } }}
            >
              {eventStatusFilters.map((status) => (
                <MenuItem key={status} value={status}>
                  {status === 'ALL' ? 'All statuses' : formatStatusLabel(status)}
                </MenuItem>
              ))}
            </TextField>
          </Stack>

          <Button variant="contained" startIcon={<AddRounded />} onClick={onCreateNew} sx={{ alignSelf: { xs: 'stretch', md: 'flex-start' } }}>
            New draft
          </Button>
        </Stack>

        {errorMessage ? <Alert severity="error">{errorMessage}</Alert> : null}

        <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} sx={{ justifyContent: 'space-between', alignItems: { md: 'center' } }}>
          <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
            <Chip label={`${totalElements} matching events`} variant="outlined" />
            {activeFilterCount > 0 ? <Chip label={`${activeFilterCount} active filters`} color="primary" variant="outlined" /> : null}
          </Stack>
          {activeFilterCount > 0 ? (
            <Button variant="text" onClick={onClearFilters}>
              Clear filters
            </Button>
          ) : null}
        </Stack>

        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Occurred</TableCell>
                <TableCell>Unit</TableCell>
                <TableCell>Status</TableCell>
                <TableCell>Description</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {isLoading ? (
                <TableSkeletonRows columnCount={4} rowCount={5} />
              ) : events.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={4}>
                    <EmptyState
                      compact
                      title="No events matched these filters"
                      description="Clear one of the filters or start a new draft to begin capturing a flaring event from this workspace."
                    />
                  </TableCell>
                </TableRow>
              ) : (
                events.map((eventRow) => (
                  <TableRow
                    key={eventRow.id}
                    hover
                    selected={selectedEventId === eventRow.id}
                    onClick={() => onSelectEvent(eventRow.id)}
                    sx={{ cursor: 'pointer' }}
                  >
                    <TableCell>{new Date(eventRow.occurredAt).toLocaleString()}</TableCell>
                    <TableCell>
                      <Stack spacing={0.25}>
                        <Typography sx={{ fontWeight: 700 }}>{eventRow.unitCode}</Typography>
                        <Typography variant="body2" color="text.secondary">
                          {eventRow.equipmentCode}
                        </Typography>
                      </Stack>
                    </TableCell>
                    <TableCell>
                      <StatusChip status={eventRow.status} />
                    </TableCell>
                    <TableCell>
                      <Typography variant="body2" color="text.secondary" sx={{ maxWidth: 220 }}>
                        {eventRow.description}
                      </Typography>
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </TableContainer>

        <TablePagination
          component="div"
          rowsPerPageOptions={[5, 10, 20]}
          count={totalElements}
          rowsPerPage={rowsPerPage}
          page={page}
          onPageChange={(_, nextPage) => onPageChange(nextPage)}
          onRowsPerPageChange={(inputEvent) => onRowsPerPageChange(Number(inputEvent.target.value))}
        />
      </Stack>
    </CardContent>
  )
}