import { zodResolver } from '@hookform/resolvers/zod'
import {
  Box,
  Button,
  Checkbox,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  FormControlLabel,
  FormGroup,
  MenuItem,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import { useEffect, useMemo } from 'react'
import { Controller, useForm } from 'react-hook-form'
import { z } from 'zod'
import type { RoleName } from '../../auth/model/auth'
import type { CreateUserInput, UpdateUserInput, UserStatus, UserSummary } from '../api/usersApi'

const roleOptions: RoleName[] = ['ADMIN', 'OPERATOR', 'SUPERVISOR', 'MANAGER', 'AUDITOR']
const statusOptions: UserStatus[] = ['ACTIVE', 'INACTIVE']

const createUserSchema = z.object({
  email: z.string().email('Enter a valid email address.'),
  displayName: z.string().min(1, 'Display name is required.').max(150, 'Display name must be 150 characters or less.'),
  password: z.string().min(8, 'Password must contain at least 8 characters.').max(72, 'Password must contain at most 72 characters.'),
  status: z.enum(['ACTIVE', 'INACTIVE']),
  roles: z.array(z.enum(roleOptions)).min(1, 'Select at least one role.'),
})

const updateUserSchema = createUserSchema.omit({ email: true, password: true })

type CreateUserFormValues = z.infer<typeof createUserSchema>
type UpdateUserFormValues = z.infer<typeof updateUserSchema>
type UserFormValues = CreateUserFormValues | (UpdateUserFormValues & Partial<Pick<CreateUserFormValues, 'email' | 'password'>>)

type UserFormDialogProps = {
  open: boolean
  user?: UserSummary | null
  isSubmitting: boolean
  onClose: () => void
  onCreate: (input: CreateUserInput) => Promise<void>
  onUpdate: (userId: string, input: UpdateUserInput) => Promise<void>
}

export function UserFormDialog({ open, user, isSubmitting, onClose, onCreate, onUpdate }: UserFormDialogProps) {
  const isEditMode = Boolean(user)
  const schema = useMemo(() => (isEditMode ? updateUserSchema : createUserSchema), [isEditMode])
  const {
    control,
    register,
    handleSubmit,
    reset,
    watch,
    setValue,
    formState: { errors },
  } = useForm<UserFormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      email: '',
      displayName: '',
      password: '',
      status: 'ACTIVE',
      roles: ['OPERATOR'],
    },
  })

  const selectedRoles = watch('roles') ?? []

  useEffect(() => {
    reset({
      email: user?.email ?? '',
      displayName: user?.displayName ?? '',
      password: '',
      status: user?.status ?? 'ACTIVE',
      roles: user?.roles ?? ['OPERATOR'],
    })
  }, [reset, user])

  const onSubmit = async (values: UserFormValues) => {
    if (isEditMode && user) {
      await onUpdate(user.id, {
        displayName: values.displayName,
        status: values.status,
        roles: values.roles,
      })
      return
    }

    await onCreate({
      email: values.email ?? '',
      displayName: values.displayName,
      password: values.password ?? '',
      status: values.status,
      roles: values.roles,
    })
  }

  const toggleRole = (role: RoleName, checked: boolean) => {
    const nextRoles = checked ? [...selectedRoles, role] : selectedRoles.filter((item) => item !== role)
    setValue('roles', nextRoles, { shouldValidate: true, shouldDirty: true })
  }

  return (
    <Dialog open={open} onClose={isSubmitting ? undefined : onClose} fullWidth maxWidth="sm">
      <DialogTitle>{isEditMode ? 'Edit user' : 'Create user'}</DialogTitle>
      <DialogContent>
        <Stack component="form" spacing={2.5} sx={{ mt: 1 }} onSubmit={handleSubmit(onSubmit)} id="user-form-dialog">
          {isEditMode ? (
            <Box>
              <Typography variant="overline" color="text.secondary">
                Managed identity
              </Typography>
              <Typography variant="h6">{user?.email}</Typography>
            </Box>
          ) : (
            <TextField
              label="Email"
              type="email"
              autoComplete="username"
              {...register('email')}
              error={Boolean(errors.email)}
              helperText={errors.email?.message}
            />
          )}

          <TextField
            label="Display name"
            {...register('displayName')}
            error={Boolean(errors.displayName)}
            helperText={errors.displayName?.message}
          />

          {!isEditMode ? (
            <TextField
              label="Temporary password"
              type="password"
              autoComplete="new-password"
              {...register('password')}
              error={Boolean(errors.password)}
              helperText={errors.password?.message}
            />
          ) : null}

          <Controller
            name="status"
            control={control}
            render={({ field }) => (
              <TextField select label="Status" {...field} error={Boolean(errors.status)} helperText={errors.status?.message}>
                {statusOptions.map((status) => (
                  <MenuItem key={status} value={status}>
                    {status}
                  </MenuItem>
                ))}
              </TextField>
            )}
          />

          <Box>
            <Typography variant="subtitle2" sx={{ mb: 1 }}>
              Roles
            </Typography>
            <FormGroup>
              {roleOptions.map((role) => (
                <FormControlLabel
                  key={role}
                  control={<Checkbox checked={selectedRoles.includes(role)} onChange={(event) => toggleRole(role, event.target.checked)} />}
                  label={role}
                />
              ))}
            </FormGroup>
            {errors.roles ? (
              <Typography variant="body2" color="error.main">
                {errors.roles.message}
              </Typography>
            ) : null}
          </Box>
        </Stack>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} disabled={isSubmitting}>
          Cancel
        </Button>
        <Button form="user-form-dialog" type="submit" variant="contained" disabled={isSubmitting}>
          {isSubmitting ? 'Saving...' : isEditMode ? 'Save changes' : 'Create user'}
        </Button>
      </DialogActions>
    </Dialog>
  )
}
