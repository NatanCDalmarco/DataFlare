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
import type { CatalogStatus, Equipment, EquipmentInput, OperationalUnit } from '../api/catalogApi'

const statusOptions: CatalogStatus[] = ['ACTIVE', 'INACTIVE']

const equipmentSchema = z.object({
  unitId: z.string().uuid('Select an operational unit.'),
  code: z.string().min(1, 'Code is required.').max(60, 'Code must be 60 characters or less.'),
  name: z.string().min(1, 'Name is required.').max(150, 'Name must be 150 characters or less.'),
  status: z.enum(['ACTIVE', 'INACTIVE']),
})

type EquipmentFormValues = z.infer<typeof equipmentSchema>

type EquipmentFormDialogProps = {
  open: boolean
  equipment?: Equipment | null
  units: OperationalUnit[]
  isSubmitting: boolean
  onClose: () => void
  onSubmit: (input: EquipmentInput) => Promise<void>
}

export function EquipmentFormDialog({ open, equipment, units, isSubmitting, onClose, onSubmit }: EquipmentFormDialogProps) {
  const {
    control,
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<EquipmentFormValues>({
    resolver: zodResolver(equipmentSchema),
    defaultValues: {
      unitId: '',
      code: '',
      name: '',
      status: 'ACTIVE',
    },
  })

  useEffect(() => {
    reset({
      unitId: equipment?.unitId ?? units[0]?.id ?? '',
      code: equipment?.code ?? '',
      name: equipment?.name ?? '',
      status: equipment?.status ?? 'ACTIVE',
    })
  }, [equipment, reset, units])

  return (
    <Dialog open={open} onClose={isSubmitting ? undefined : onClose} fullWidth maxWidth="sm">
      <DialogTitle>{equipment ? 'Edit equipment' : 'Create equipment'}</DialogTitle>
      <DialogContent>
        <Stack component="form" spacing={2.5} sx={{ mt: 1 }} id="equipment-form-dialog" onSubmit={handleSubmit(onSubmit)}>
          <Controller
            name="unitId"
            control={control}
            render={({ field }) => (
              <TextField select label="Operational unit" {...field} error={Boolean(errors.unitId)} helperText={errors.unitId?.message}>
                {units.map((unit) => (
                  <MenuItem key={unit.id} value={unit.id}>
                    {unit.code} · {unit.name}
                  </MenuItem>
                ))}
              </TextField>
            )}
          />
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
        <Button form="equipment-form-dialog" type="submit" variant="contained" disabled={isSubmitting || units.length === 0}>
          {isSubmitting ? 'Saving...' : equipment ? 'Save changes' : 'Create equipment'}
        </Button>
      </DialogActions>
    </Dialog>
  )
}
