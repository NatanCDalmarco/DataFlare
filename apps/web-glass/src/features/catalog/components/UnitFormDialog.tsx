import { zodResolver } from '@hookform/resolvers/zod'
import {
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  MenuItem,
  Stack,
  TextField,
} from '@mui/material'
import { useEffect } from 'react'
import { Controller, useForm } from 'react-hook-form'
import { z } from 'zod'
import type { CatalogStatus, OperationalUnit, OperationalUnitInput } from '../api/catalogApi'

const statusOptions: CatalogStatus[] = ['ACTIVE', 'INACTIVE']

const unitSchema = z.object({
  code: z.string().min(1, 'Code is required.').max(60, 'Code must be 60 characters or less.'),
  name: z.string().min(1, 'Name is required.').max(150, 'Name must be 150 characters or less.'),
  status: z.enum(['ACTIVE', 'INACTIVE']),
})

type UnitFormValues = z.infer<typeof unitSchema>

type UnitFormDialogProps = {
  open: boolean
  unit?: OperationalUnit | null
  isSubmitting: boolean
  onClose: () => void
  onSubmit: (input: OperationalUnitInput) => Promise<void>
}

export function UnitFormDialog({ open, unit, isSubmitting, onClose, onSubmit }: UnitFormDialogProps) {
  const {
    control,
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<UnitFormValues>({
    resolver: zodResolver(unitSchema),
    defaultValues: {
      code: '',
      name: '',
      status: 'ACTIVE',
    },
  })

  useEffect(() => {
    reset({
      code: unit?.code ?? '',
      name: unit?.name ?? '',
      status: unit?.status ?? 'ACTIVE',
    })
  }, [reset, unit])

  return (
    <Dialog open={open} onClose={isSubmitting ? undefined : onClose} fullWidth maxWidth="sm">
      <DialogTitle>{unit ? 'Edit unit' : 'Create unit'}</DialogTitle>
      <DialogContent>
        <Stack component="form" spacing={2.5} sx={{ mt: 1 }} id="unit-form-dialog" onSubmit={handleSubmit(onSubmit)}>
          <TextField label="Code" {...register('code')} error={Boolean(errors.code)} helperText={errors.code?.message} />
          <TextField label="Name" {...register('name')} error={Boolean(errors.name)} helperText={errors.name?.message} />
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
        </Stack>
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} disabled={isSubmitting}>
          Cancel
        </Button>
        <Button form="unit-form-dialog" type="submit" variant="contained" disabled={isSubmitting}>
          {isSubmitting ? 'Saving...' : unit ? 'Save changes' : 'Create unit'}
        </Button>
      </DialogActions>
    </Dialog>
  )
}
