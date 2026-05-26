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
import { createEquipment, listEquipment, listUnits, updateEquipment, type CatalogStatus, type Equipment, type OperationalUnit } from '../api/catalogApi'
import { EquipmentFormDialog } from './EquipmentFormDialog'

const statusFilters: Array<CatalogStatus | 'ALL'> = ['ALL', 'ACTIVE', 'INACTIVE']

export function EquipmentCatalogSection() {
  const queryClient = useQueryClient()
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState<CatalogStatus | 'ALL'>('ALL')
  const [unitId, setUnitId] = useState<string | 'ALL'>('ALL')
  const [page, setPage] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(10)
  const [dialogOpen, setDialogOpen] = useState(false)
  const [selectedEquipment, setSelectedEquipment] = useState<Equipment | null>(null)
  const deferredSearch = useDeferredValue(search.trim())

  const unitsQuery = useQuery({
    queryKey: ['catalog', 'units', 'selection'],
    queryFn: async () => (await listUnits({ page: 0, size: 200, status: 'ALL' })).content,
    staleTime: 60_000,
  })

  const equipmentQuery = useQuery({
    queryKey: ['catalog', 'equipment', { deferredSearch, status, unitId, page, rowsPerPage }],
    queryFn: () => listEquipment({ page, size: rowsPerPage, search: deferredSearch, status, unitId }),
    placeholderData: (previousData) => previousData,
  })

  const createMutation = useMutation({
    mutationFn: createEquipment,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['catalog', 'equipment'] })
      setDialogOpen(false)
      setSelectedEquipment(null)
    },
  })

  const updateMutation = useMutation({
    mutationFn: ({ equipmentId, input }: { equipmentId: string; input: Parameters<typeof updateEquipment>[1] }) => updateEquipment(equipmentId, input),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['catalog', 'equipment'] })
      setDialogOpen(false)
      setSelectedEquipment(null)
    },
  })

  const mutationError = useMemo(() => {
    if (createMutation.isError) {
      return getApiErrorMessage(createMutation.error, 'Unable to create the equipment item.')
    }
    if (updateMutation.isError) {
      return getApiErrorMessage(updateMutation.error, 'Unable to update the equipment item.')
    }
    return null
  }, [createMutation.error, createMutation.isError, updateMutation.error, updateMutation.isError])

  const units = unitsQuery.data ?? []

  return (
    <Card>
      <CardContent>
        <Stack spacing={2.5}>
          <Stack direction={{ xs: 'column', lg: 'row' }} spacing={2} sx={{ justifyContent: 'space-between' }}>
            <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} useFlexGap sx={{ flex: 1, flexWrap: { md: 'wrap' } }}>
              <TextField
                label="Search equipment"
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
                label="Unit"
                value={unitId}
                onChange={(event) => {
                  setUnitId(event.target.value)
                  setPage(0)
                }}
                sx={{ flex: { md: '1 1 220px', lg: '0 1 220px' } }}
              >
                <MenuItem value="ALL">All units</MenuItem>
                {units.map((unit) => (
                  <MenuItem key={unit.id} value={unit.id}>
                    {unit.code} · {unit.name}
                  </MenuItem>
                ))}
              </TextField>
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
            <Button
              variant="contained"
              startIcon={<AddRounded />}
              onClick={() => { setSelectedEquipment(null); setDialogOpen(true) }}
              disabled={units.length === 0}
              sx={{ alignSelf: { xs: 'stretch', lg: 'flex-start' } }}
            >
              Create equipment
            </Button>
          </Stack>

          {unitsQuery.isError ? <Alert severity="error">{getApiErrorMessage(unitsQuery.error, 'Unable to load units for the equipment form.')}</Alert> : null}
          {equipmentQuery.isError ? <Alert severity="error">{getApiErrorMessage(equipmentQuery.error, 'Unable to load equipment.')}</Alert> : null}
          {mutationError ? <Alert severity="error">{mutationError}</Alert> : null}
          {units.length === 0 && !unitsQuery.isLoading ? (
            <Alert severity="info">Create at least one operational unit before adding equipment.</Alert>
          ) : null}

          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Equipment</TableCell>
                  <TableCell>Unit</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell>Updated</TableCell>
                  <TableCell align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {equipmentQuery.isLoading ? (
                  <TableRow>
                    <TableCell colSpan={5}>
                      <Stack direction="row" spacing={1.5} sx={{ alignItems: 'center', py: 2 }}>
                        <CircularProgress size={22} />
                        <Typography>Loading equipment...</Typography>
                      </Stack>
                    </TableCell>
                  </TableRow>
                ) : (equipmentQuery.data?.content ?? []).length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={5}>
                      <Typography color="text.secondary" sx={{ py: 2 }}>
                        No equipment matches the current filters.
                      </Typography>
                    </TableCell>
                  </TableRow>
                ) : (
                  (equipmentQuery.data?.content ?? []).map((equipment) => (
                    <TableRow key={equipment.id} hover>
                      <TableCell>
                        <Stack spacing={0.25}>
                          <Typography sx={{ fontWeight: 700 }}>{equipment.name}</Typography>
                          <Typography variant="body2" color="text.secondary">
                            {equipment.code}
                          </Typography>
                        </Stack>
                      </TableCell>
                      <TableCell>
                        <Typography sx={{ fontWeight: 700 }}>{equipment.unitCode}</Typography>
                        <Typography variant="body2" color="text.secondary">
                          {equipment.unitName}
                        </Typography>
                      </TableCell>
                      <TableCell>
                        <Chip label={equipment.status} size="small" color={equipment.status === 'ACTIVE' ? 'success' : 'default'} />
                      </TableCell>
                      <TableCell>{new Date(equipment.updatedAt).toLocaleString()}</TableCell>
                      <TableCell align="right">
                        <IconButton aria-label={`Edit ${equipment.name}`} onClick={() => { setSelectedEquipment(equipment); setDialogOpen(true) }}>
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
            count={equipmentQuery.data?.totalElements ?? 0}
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

      <EquipmentFormDialog
        open={dialogOpen}
        equipment={selectedEquipment}
        units={units as OperationalUnit[]}
        isSubmitting={createMutation.isPending || updateMutation.isPending}
        onClose={() => { setDialogOpen(false); setSelectedEquipment(null) }}
        onSubmit={async (input) => {
          if (selectedEquipment) {
            await updateMutation.mutateAsync({ equipmentId: selectedEquipment.id, input })
            return
          }

          await createMutation.mutateAsync(input)
        }}
      />
    </Card>
  )
}
