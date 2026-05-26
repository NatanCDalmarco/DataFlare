import EditRounded from '@mui/icons-material/EditRounded'
import PersonAddRounded from '@mui/icons-material/PersonAddRounded'
import SearchRounded from '@mui/icons-material/SearchRounded'
import {
  Alert,
  Button,
  Card,
  CardContent,
  Chip,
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
import type { RoleName } from '../../auth/model/auth'
import { createUser, listUsers, updateUser, type UserStatus, type UserSummary } from '../api/usersApi'
import { UserFormDialog } from '../components/UserFormDialog'
import { getApiErrorMessage } from '../../../shared/api/apiError'
import { EmptyState } from '../../../shared/ui/EmptyState'
import { PageHeader } from '../../../shared/ui/PageHeader'
import { StatusChip } from '../../../shared/ui/StatusChip'
import { TableSkeletonRows } from '../../../shared/ui/TableSkeletonRows'

const statusFilters: Array<UserStatus | 'ALL'> = ['ALL', 'ACTIVE', 'INACTIVE']
const roleFilters: Array<RoleName | 'ALL'> = ['ALL', 'ADMIN', 'OPERATOR', 'SUPERVISOR', 'MANAGER', 'AUDITOR']

export function AdminPage() {
  const queryClient = useQueryClient()
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState<UserStatus | 'ALL'>('ALL')
  const [role, setRole] = useState<RoleName | 'ALL'>('ALL')
  const [page, setPage] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(10)
  const [dialogOpen, setDialogOpen] = useState(false)
  const [selectedUser, setSelectedUser] = useState<UserSummary | null>(null)
  const deferredSearch = useDeferredValue(search.trim())

  const usersQuery = useQuery({
    queryKey: ['users', { deferredSearch, status, role, page, rowsPerPage }],
    queryFn: () => listUsers({ page, size: rowsPerPage, search: deferredSearch, status, role }),
    placeholderData: (previousData) => previousData,
  })

  const createUserMutation = useMutation({
    mutationFn: createUser,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['users'] })
      setDialogOpen(false)
      setSelectedUser(null)
    },
  })

  const updateUserMutation = useMutation({
    mutationFn: ({ userId, input }: { userId: string; input: Parameters<typeof updateUser>[1] }) => updateUser(userId, input),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['users'] })
      setDialogOpen(false)
      setSelectedUser(null)
    },
  })

  const mutationErrorMessage = useMemo(() => {
    if (createUserMutation.isError) {
      return getApiErrorMessage(createUserMutation.error, 'Unable to create the user.')
    }

    if (updateUserMutation.isError) {
      return getApiErrorMessage(updateUserMutation.error, 'Unable to update the user.')
    }

    return null
  }, [createUserMutation.error, createUserMutation.isError, updateUserMutation.error, updateUserMutation.isError])

  const activeFilterCount = Number(Boolean(search.trim())) + Number(status !== 'ALL') + Number(role !== 'ALL')

  const openCreateDialog = () => {
    setSelectedUser(null)
    setDialogOpen(true)
  }

  const openEditDialog = (user: UserSummary) => {
    setSelectedUser(user)
    setDialogOpen(true)
  }

  const rows = usersQuery.data?.content ?? []

  const clearFilters = () => {
    setSearch('')
    setStatus('ALL')
    setRole('ALL')
    setPage(0)
  }

  return (
    <Stack spacing={3}>
      <PageHeader
        eyebrow="Administration"
        title="Identity administration workspace"
        description="Manage phase-1 users, role assignments, and activation state from the authenticated shell. The backend remains the source of truth and this screen stays scoped to admin-only identity operations."
      />

      <Card>
        <CardContent>
          <Stack spacing={2.5}>
            <Stack direction={{ xs: 'column', lg: 'row' }} spacing={2} sx={{ justifyContent: 'space-between' }}>
              <Stack direction={{ xs: 'column', md: 'row' }} spacing={2} sx={{ flex: 1 }}>
                <TextField
                  value={search}
                  onChange={(event) => {
                    setSearch(event.target.value)
                    setPage(0)
                  }}
                  label="Search users"
                  placeholder="Email or display name"
                  slotProps={{
                    input: {
                      startAdornment: (
                        <InputAdornment position="start">
                          <SearchRounded fontSize="small" />
                        </InputAdornment>
                      ),
                    },
                  }}
                  sx={{ minWidth: { md: 260 } }}
                />
                <TextField
                  select
                  label="Status"
                  value={status}
                  onChange={(event) => {
                    setStatus(event.target.value as UserStatus | 'ALL')
                    setPage(0)
                  }}
                  sx={{ minWidth: { md: 180 } }}
                >
                  {statusFilters.map((option) => (
                    <MenuItem key={option} value={option}>
                      {option === 'ALL' ? 'All statuses' : option}
                    </MenuItem>
                  ))}
                </TextField>
                <TextField
                  select
                  label="Role"
                  value={role}
                  onChange={(event) => {
                    setRole(event.target.value as RoleName | 'ALL')
                    setPage(0)
                  }}
                  sx={{ minWidth: { md: 180 } }}
                >
                  {roleFilters.map((option) => (
                    <MenuItem key={option} value={option}>
                      {option === 'ALL' ? 'All roles' : option}
                    </MenuItem>
                  ))}
                </TextField>
              </Stack>

              <Button variant="contained" startIcon={<PersonAddRounded />} onClick={openCreateDialog}>
                Create user
              </Button>
            </Stack>

            {mutationErrorMessage ? <Alert severity="error">{mutationErrorMessage}</Alert> : null}
            {usersQuery.isError ? <Alert severity="error">{getApiErrorMessage(usersQuery.error, 'Unable to load users.')}</Alert> : null}

            <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5} sx={{ justifyContent: 'space-between', alignItems: { md: 'center' } }}>
              <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
                <Chip label={`${usersQuery.data?.totalElements ?? 0} matching users`} variant="outlined" />
                {activeFilterCount > 0 ? <Chip label={`${activeFilterCount} active filters`} color="primary" variant="outlined" /> : null}
              </Stack>
              {activeFilterCount > 0 ? (
                <Button variant="text" onClick={clearFilters}>
                  Clear filters
                </Button>
              ) : null}
            </Stack>

            <TableContainer>
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>User</TableCell>
                    <TableCell>Status</TableCell>
                    <TableCell>Roles</TableCell>
                    <TableCell>Updated</TableCell>
                    <TableCell align="right">Actions</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {usersQuery.isLoading ? (
                    <TableSkeletonRows columnCount={5} rowCount={5} />
                  ) : rows.length === 0 ? (
                    <TableRow>
                      <TableCell colSpan={5}>
                        <EmptyState
                          compact
                          title="No users matched these filters"
                          description="Try broadening the search, clearing one of the filters, or create a new user if this workspace is still empty."
                        />
                      </TableCell>
                    </TableRow>
                  ) : (
                    rows.map((user) => (
                      <TableRow key={user.id} hover>
                        <TableCell>
                          <Stack spacing={0.25}>
                            <Typography sx={{ fontWeight: 700 }}>{user.displayName}</Typography>
                            <Typography variant="body2" color="text.secondary">
                              {user.email}
                            </Typography>
                          </Stack>
                        </TableCell>
                        <TableCell>
                          <StatusChip status={user.status} />
                        </TableCell>
                        <TableCell>
                          <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
                            {user.roles.map((currentRole) => (
                              <Chip key={`${user.id}-${currentRole}`} label={currentRole} size="small" variant="outlined" />
                            ))}
                          </Stack>
                        </TableCell>
                        <TableCell>{new Date(user.updatedAt).toLocaleString()}</TableCell>
                        <TableCell align="right">
                          <IconButton aria-label={`Edit ${user.displayName}`} onClick={() => openEditDialog(user)}>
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
              count={usersQuery.data?.totalElements ?? 0}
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
      </Card>

      <UserFormDialog
        open={dialogOpen}
        user={selectedUser}
        isSubmitting={createUserMutation.isPending || updateUserMutation.isPending}
        onClose={() => {
          setDialogOpen(false)
          setSelectedUser(null)
        }}
        onCreate={async (input) => {
          await createUserMutation.mutateAsync(input)
        }}
        onUpdate={async (userId, input) => {
          await updateUserMutation.mutateAsync({ userId, input })
        }}
      />
    </Stack>
  )
}
