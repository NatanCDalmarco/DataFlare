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
import { createUnit, listUnits, updateUnit, type CatalogStatus, type OperationalUnit } from '../api/catalogApi'
import { UnitFormDialog } from './UnitFormDialog'

const statusFilters: Array<CatalogStatus | 'ALL'> = ['ALL', 'ACTIVE', 'INACTIVE']

export function UnitsCatalogSection() {
  const queryClient = useQueryClient()
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState<CatalogStatus | 'ALL'>('ALL')
  const [page, setPage] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(10)
  const [dialogOpen, setDialogOpen] = useState(false)
  const [selectedUnit, setSelectedUnit] = useState<OperationalUnit | null>(null)
  const deferredSearch = useDeferredValue(search.trim())

  const unitsQuery = useQuery({
    queryKey: ['catalog', 'units', { deferredSearch, status, page, rowsPerPage }],
    queryFn: () => listUnits({ page, size: rowsPerPage, search: deferredSearch, status }),
    placeholderData: (previousData) => previousData,
  })

  const createMutation = useMutation({
    mutationFn: createUnit,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['catalog', 'units'] })
      setDialogOpen(false)
      setSelectedUnit(null)
    },
  })

  const updateMutation = useMutation({
    mutationFn: ({ unitId, input }: { unitId: string; input: Parameters<typeof updateUnit>[1] }) => updateUnit(unitId, input),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['catalog', 'units'] })
      setDialogOpen(false)
      setSelectedUnit(null)
    },
  })

  const mutationError = useMemo(() => {
    if (createMutation.isError) {
      return getApiErrorMessage(createMutation.error, 'Unable to create the unit.')
    }
    if (updateMutation.isError) {
      return getApiErrorMessage(updateMutation.error, 'Unable to update the unit.')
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
                label="Search units"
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
            <Button variant="contained" startIcon={<AddRounded />} onClick={() => { setSelectedUnit(null); setDialogOpen(true) }} sx={{ alignSelf: { xs: 'stretch', lg: 'flex-start' } }}>
              Create unit
            </Button>
          </Stack>

          {unitsQuery.isError ? <Alert severity="error">{getApiErrorMessage(unitsQuery.error, 'Unable to load units.')}</Alert> : null}
          {mutationError ? <Alert severity="error">{mutationError}</Alert> : null}

          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Code</TableCell>
                  <TableCell>Name</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Updated</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {unitsQuery.isLoading ? (
                  <TableRow>
                    <TableCell colSpan={5}>
                      <Stack direction="row" spacing={1.5} sx={{ alignItems: 'center', py: 2 }}>
                        <CircularProgress size={22} />
                        <Typography>Loading operational units...</Typography>
                      </Stack>
                    </TableCell>
                  </TableRow>
                ) : (unitsQuery.data?.content ?? []).length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={5}>
                      <Typography color="text.secondary" sx={{ py: 2 }}>
                        No operational units match the current filters.
                      </Typography>
                    </TableCell>
                  </TableRow>
                ) : (
                  (unitsQuery.data?.content ?? []).map((unit) => (
                    <TableRow key={unit.id} hover>
                      <TableCell>{unit.code}</TableCell>
                      <TableCell>{unit.name}</TableCell>
                      <TableCell>
                        <Chip label={unit.status} size="small" color={unit.status === 'ACTIVE' ? 'success' : 'default'} />
                      </TableCell>
                      <TableCell>{new Date(unit.updatedAt).toLocaleString()}</TableCell>
                      <TableCell align="right">
                        <IconButton aria-label={`Edit ${unit.name}`} onClick={() => { setSelectedUnit(unit); setDialogOpen(true) }}>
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
            count={unitsQuery.data?.totalElements ?? 0}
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

      <UnitFormDialog
        open={dialogOpen}
        unit={selectedUnit}
        isSubmitting={createMutation.isPending || updateMutation.isPending}
        onClose={() => { setDialogOpen(false); setSelectedUnit(null) }}
        onSubmit={async (input) => {
          if (selectedUnit) {
            await updateMutation.mutateAsync({ unitId: selectedUnit.id, input })
            return
          }

          await createMutation.mutateAsync(input)
        }}
      />
    </Card>
  )
}
