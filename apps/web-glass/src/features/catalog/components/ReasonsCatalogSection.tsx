import AddRounded from '@mui/icons-material/AddRounded'
import EditRounded from '@mui/icons-material/EditRounded'
import SearchRounded from '@mui/icons-material/SearchRounded'
import {
  Alert,
  Button,
  Card,
  CardContent,
  Chip,
  CircularProgress,
  IconButton,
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
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useDeferredValue, useMemo, useState } from 'react'
import { getApiErrorMessage } from '../../../shared/api/apiError'
import { createReason, listReasons, updateReason, type CatalogStatus, type Reason } from '../api/catalogApi'
import { ReasonFormDialog } from './ReasonFormDialog'

const statusFilters: Array<CatalogStatus | 'ALL'> = ['ALL', 'ACTIVE', 'INACTIVE']

export function ReasonsCatalogSection() {
  const queryClient = useQueryClient()
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState<CatalogStatus | 'ALL'>('ALL')
  const [page, setPage] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(10)
  const [dialogOpen, setDialogOpen] = useState(false)
  const [selectedReason, setSelectedReason] = useState<Reason | null>(null)
  const deferredSearch = useDeferredValue(search.trim())

  const reasonsQuery = useQuery({
    queryKey: ['catalog', 'reasons', { deferredSearch, status, page, rowsPerPage }],
    queryFn: () => listReasons({ page, size: rowsPerPage, search: deferredSearch, status }),
    placeholderData: (previousData) => previousData,
  })

  const createMutation = useMutation({
    mutationFn: createReason,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['catalog', 'reasons'] })
      setDialogOpen(false)
      setSelectedReason(null)
    },
  })

  const updateMutation = useMutation({
    mutationFn: ({ reasonId, input }: { reasonId: string; input: Parameters<typeof updateReason>[1] }) => updateReason(reasonId, input),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['catalog', 'reasons'] })
      setDialogOpen(false)
      setSelectedReason(null)
    },
  })

  const mutationError = useMemo(() => {
    if (createMutation.isError) {
      return getApiErrorMessage(createMutation.error, 'Unable to create the reason item.')
    }
    if (updateMutation.isError) {
      return getApiErrorMessage(updateMutation.error, 'Unable to update the reason item.')
    }
    return null
  }, [createMutation.error, createMutation.isError, updateMutation.error, updateMutation.isError])

  return (
    <Card>
      <CardContent>
        <Stack spacing={2.5}>
          <Stack direction={{ xs: 'column', lg: 'row' }} spacing={2} sx={{ justifyContent: 'space-between' }}>
            <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} useFlexGap sx={{ flex: 1, flexWrap: { md: 'wrap' } }}>
              <TextField
                label="Search reasons"
                value={search}
                onChange={(event) => {
                  setSearch(event.target.value)
                  setPage(0)
                }}
                placeholder="Code or name"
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
                value={status}
                onChange={(event) => {
                  setStatus(event.target.value as CatalogStatus | 'ALL')
                  setPage(0)
                }}
                sx={{ flex: { md: '1 1 180px', lg: '0 1 180px' } }}
              >
                {statusFilters.map((option) => (
                  <MenuItem key={option} value={option}>
                    {option === 'ALL' ? 'All statuses' : option}
                  </MenuItem>
                ))}
              </TextField>
            </Stack>
            <Button variant="contained" startIcon={<AddRounded />} onClick={() => { setSelectedReason(null); setDialogOpen(true) }} sx={{ alignSelf: { xs: 'stretch', lg: 'flex-start' } }}>
              Create reason
            </Button>
          </Stack>

          {reasonsQuery.isError ? <Alert severity="error">{getApiErrorMessage(reasonsQuery.error, 'Unable to load reasons.')}</Alert> : null}
          {mutationError ? <Alert severity="error">{mutationError}</Alert> : null}

          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Reason</TableCell>
                  <TableCell>Description</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Updated</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {reasonsQuery.isLoading ? (
                  <TableRow>
                    <TableCell colSpan={5}>
                      <Stack direction="row" spacing={1.5} sx={{ alignItems: 'center', py: 2 }}>
                        <CircularProgress size={22} />
                        <Typography>Loading reasons...</Typography>
                      </Stack>
                    </TableCell>
                  </TableRow>
                ) : (reasonsQuery.data?.content ?? []).length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={5}>
                      <Typography color="text.secondary" sx={{ py: 2 }}>
                        No reasons match the current filters.
                      </Typography>
                    </TableCell>
                  </TableRow>
                ) : (
                  (reasonsQuery.data?.content ?? []).map((reason) => (
                    <TableRow key={reason.id} hover>
                      <TableCell>
                        <Stack spacing={0.25}>
                          <Typography sx={{ fontWeight: 700 }}>{reason.name}</Typography>
                          <Typography variant="body2" color="text.secondary">
                            {reason.code}
                          </Typography>
                        </Stack>
                      </TableCell>
                      <TableCell>{reason.description || 'No description provided.'}</TableCell>
                      <TableCell>
                        <Chip label={reason.status} size="small" color={reason.status === 'ACTIVE' ? 'success' : 'default'} />
                      </TableCell>
                      <TableCell>{new Date(reason.updatedAt).toLocaleString()}</TableCell>
                      <TableCell align="right">
                        <IconButton aria-label={`Edit ${reason.name}`} onClick={() => { setSelectedReason(reason); setDialogOpen(true) }}>
                          <EditRounded fontSize="small" />
                        </IconButton>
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
            count={reasonsQuery.data?.totalElements ?? 0}
            rowsPerPage={rowsPerPage}
            page={page}
            onPageChange={(_, nextPage) => setPage(nextPage)}
            onRowsPerPageChange={(event) => {
              setRowsPerPage(Number(event.target.value))
              setPage(0)
            }}
          />
        </Stack>
      </CardContent>

      <ReasonFormDialog
        open={dialogOpen}
        reason={selectedReason}
        isSubmitting={createMutation.isPending || updateMutation.isPending}
        onClose={() => { setDialogOpen(false); setSelectedReason(null) }}
        onSubmit={async (input) => {
          if (selectedReason) {
            await updateMutation.mutateAsync({ reasonId: selectedReason.id, input })
            return
          }

          await createMutation.mutateAsync(input)
        }}
      />
    </Card>
  )
}
