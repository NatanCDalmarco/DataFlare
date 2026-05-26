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
import type { CatalogStatus, Reason, ReasonInput } from '../api/catalogApi'

const statusOptions: CatalogStatus[] = ['ACTIVE', 'INACTIVE']

const reasonSchema = z.object({
  code: z.string().min(1, 'Code is required.').max(60, 'Code must be 60 characters or less.'),
  name: z.string().min(1, 'Name is required.').max(150, 'Name must be 150 characters or less.'),
  description: z.string().max(500, 'Description must be 500 characters or less.'),
  status: z.enum(['ACTIVE', 'INACTIVE']),
})

type ReasonFormValues = z.infer<typeof reasonSchema>

type ReasonFormDialogProps = {
  open: boolean
  reason?: Reason | null
  isSubmitting: boolean
  onClose: () => void
  onSubmit: (input: ReasonInput) => Promise<void>
}

export function ReasonFormDialog({ open, reason, isSubmitting, onClose, onSubmit }: ReasonFormDialogProps) {
  const {
    control,
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<ReasonFormValues>({
    resolver: zodResolver(reasonSchema),
    defaultValues: {
      code: '',
      name: '',
      description: '',
      status: 'ACTIVE',
    },
  })

  useEffect(() => {
    reset({
      code: reason?.code ?? '',
      name: reason?.name ?? '',
      description: reason?.description ?? '',
      status: reason?.status ?? 'ACTIVE',
    })
  }, [reason, reset])

  const handleFormSubmit = async (values: ReasonFormValues) => {
    await onSubmit(values)
  }

  return (
    <Dialog open={open} onClose={isSubmitting ? undefined : onClose} fullWidth maxWidth="sm">
      <DialogTitle>{reason ? 'Edit reason' : 'Create reason'}</DialogTitle>
      <DialogContent>
        <Stack component="form" spacing={2.5} sx={{ mt: 1 }} id="reason-form-dialog" onSubmit={handleSubmit(handleFormSubmit)}>
          <TextField label="Code" {...register('code')} error={Boolean(errors.code)} helperText={errors.code?.message} />
          <TextField label="Name" {...register('name')} error={Boolean(errors.name)} helperText={errors.name?.message} />
          <TextField
            label="Description"
            multiline
            minRows={3}
            {...register('description')}
            error={Boolean(errors.description)}
            helperText={errors.description?.message}
          />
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
        <Button form="reason-form-dialog" type="submit" variant="contained" disabled={isSubmitting}>
          {isSubmitting ? 'Saving...' : reason ? 'Save changes' : 'Create reason'}
        </Button>
      </DialogActions>
    </Dialog>
  )
}
