import { Alert, Box, Button, CardContent, Chip, Divider, MenuItem, Stack, TextField, Typography } from '@mui/material'
import { Controller, type UseFormReturn } from 'react-hook-form'
import AddRounded from '@mui/icons-material/AddRounded'
import EditRounded from '@mui/icons-material/EditRounded'
import PublishRounded from '@mui/icons-material/PublishRounded'
import type { Equipment, OperationalUnit, Reason } from '../../catalog/api/catalogApi'
import type { FlaringEvent } from '../api/eventsApi'
import type { EventFormValues } from '../eventsWorkspace'

type EventFormSectionProps = {
  form: UseFormReturn<EventFormValues>
  isCreateRoute: boolean
  selectedEvent: FlaringEvent | null
  canMutateSelectedEvent: boolean
  unitOptions: OperationalUnit[]
  equipmentOptions: Equipment[]
  reasonOptions: Reason[]
  unitsLoading: boolean
  equipmentLoading: boolean
  reasonsLoading: boolean
  equipmentResetNotice: string | null
  onDismissEquipmentResetNotice: () => void
  onUnitChange: (unitId: string) => void
  onSubmitForm: (event?: React.BaseSyntheticEvent) => Promise<void> | void
  onSubmitEvent: () => Promise<void>
  mutationErrorMessage: string | null
  createPending: boolean
  updatePending: boolean
  submitPending: boolean
}

function SectionHeader({ eyebrow, title, description }: { eyebrow: string; title: string; description: string }) {
  return (
    <Stack spacing={0.75}>
      <Typography variant="overline" color="primary.main">
        {eyebrow}
      </Typography>
      <Typography variant="h6">{title}</Typography>
      <Typography color="text.secondary">{description}</Typography>
    </Stack>
  )
}

export function EventFormSection({
  form,
  isCreateRoute,
  selectedEvent,
  canMutateSelectedEvent,
  unitOptions,
  equipmentOptions,
  reasonOptions,
  unitsLoading,
  equipmentLoading,
  reasonsLoading,
  equipmentResetNotice,
  onDismissEquipmentResetNotice,
  onUnitChange,
  onSubmitForm,
  onSubmitEvent,
  mutationErrorMessage,
  createPending,
  updatePending,
  submitPending,
}: EventFormSectionProps) {
  const selectedUnitId = form.watch('unitId')
  const isDirty = form.formState.isDirty
  const actionHint = isCreateRoute
    ? 'Save this draft first. You can attach evidence and submit once the event exists as a record.'
    : !canMutateSelectedEvent
      ? 'This event is locked in registration. Review context remains visible above, but the record cannot be changed here.'
      : isDirty
        ? 'Save your latest edits before you submit the event into workflow.'
        : 'When the record and evidence look complete, submit the event for review.'

  return (
    <CardContent>
      <Stack spacing={3} component="form" onSubmit={onSubmitForm}>
        {mutationErrorMessage ? <Alert severity="error">{mutationErrorMessage}</Alert> : null}
        {!isCreateRoute && selectedEvent && !canMutateSelectedEvent ? (
          <Alert severity="info">This event is currently read-only in the registration workspace.</Alert>
        ) : null}
        {equipmentResetNotice ? (
          <Alert severity="info" onClose={onDismissEquipmentResetNotice}>
            {equipmentResetNotice}
          </Alert>
        ) : null}

        <Stack spacing={2}>
          <SectionHeader
            eyebrow="Operational context"
            title="Where and why did this flaring happen?"
            description="Pick the active unit, equipment, and flaring reason so the backend can validate a consistent operational reference."
          />
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
            <Controller
              control={form.control}
              name="unitId"
              render={({ field, fieldState }) => (
                <TextField
                  {...field}
                  select
                  label="Operational unit"
                  fullWidth
                  disabled={!canMutateSelectedEvent || unitsLoading}
                  error={Boolean(fieldState.error)}
                  helperText={fieldState.error?.message ?? 'Only active units appear here.'}
                  onChange={(inputEvent) => onUnitChange(inputEvent.target.value)}
                >
                  <MenuItem value="">Select a unit</MenuItem>
                  {unitOptions.map((unit) => (
                    <MenuItem key={unit.id} value={unit.id}>
                      {unit.code} · {unit.name}
                    </MenuItem>
                  ))}
                </TextField>
              )}
            />

            <Controller
              control={form.control}
              name="equipmentId"
              render={({ field, fieldState }) => (
                <TextField
                  {...field}
                  select
                  label="Equipment"
                  fullWidth
                  disabled={!canMutateSelectedEvent || !selectedUnitId || equipmentLoading}
                  error={Boolean(fieldState.error)}
                  helperText={
                    fieldState.error?.message ??
                    (selectedUnitId ? 'Pick equipment that belongs to the selected unit.' : 'Select a unit first to load compatible equipment.')
                  }
                  onChange={(inputEvent) => {
                    onDismissEquipmentResetNotice()
                    field.onChange(inputEvent.target.value)
                  }}
                >
                  <MenuItem value="">Select equipment</MenuItem>
                  {equipmentOptions.map((equipment) => (
                    <MenuItem key={equipment.id} value={equipment.id}>
                      {equipment.code} · {equipment.name}
                    </MenuItem>
                  ))}
                </TextField>
              )}
            />
          </Stack>

          <Controller
            control={form.control}
            name="reasonId"
            render={({ field, fieldState }) => (
              <TextField
                {...field}
                select
                label="Flaring reason"
                fullWidth
                disabled={!canMutateSelectedEvent || reasonsLoading}
                error={Boolean(fieldState.error)}
                helperText={fieldState.error?.message ?? 'Use the catalog reason that best explains why the flare was necessary.'}
              >
                <MenuItem value="">Select a reason</MenuItem>
                {reasonOptions.map((reason) => (
                  <MenuItem key={reason.id} value={reason.id}>
                    {reason.code} · {reason.name}
                  </MenuItem>
                ))}
              </TextField>
            )}
          />
        </Stack>

        <Divider />

        <Stack spacing={2}>
          <SectionHeader
            eyebrow="Occurrence details"
            title="Capture the event timing and volume"
            description="These fields should reflect the measured or verified operating condition for the flare event."
          />
          <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
            <TextField
              label="Occurred at"
              type="datetime-local"
              fullWidth
              disabled={!canMutateSelectedEvent}
              error={Boolean(form.formState.errors.occurredAt)}
              helperText={form.formState.errors.occurredAt?.message}
              {...form.register('occurredAt')}
            />

            <TextField
              label="Burned volume"
              type="number"
              fullWidth
              disabled={!canMutateSelectedEvent}
              error={Boolean(form.formState.errors.burnedVolume)}
              helperText={form.formState.errors.burnedVolume?.message ?? 'Use the same unit convention already adopted by the backend.'}
              slotProps={{ htmlInput: { min: '0.001', step: '0.001' } }}
              {...form.register('burnedVolume')}
            />
          </Stack>
        </Stack>

        <Divider />

        <Stack spacing={2}>
          <SectionHeader
            eyebrow="Narrative"
            title="Describe what happened"
            description="Write the operational context clearly enough that a reviewer can understand the event without extra back-and-forth."
          />
          <TextField
            label="Operational description"
            multiline
            minRows={5}
            fullWidth
            disabled={!canMutateSelectedEvent}
            error={Boolean(form.formState.errors.description)}
            helperText={form.formState.errors.description?.message ?? 'Summarize the operational situation, why flaring was needed, and any key constraints or observations.'}
            {...form.register('description')}
          />
        </Stack>

        <Box
          sx={{
            position: 'sticky',
            bottom: 12,
            zIndex: 1,
            pt: 2,
            mt: 1,
            background: 'linear-gradient(180deg, rgba(244,240,231,0) 0%, rgba(244,240,231,0.94) 34%, rgba(244,240,231,0.98) 100%)',
          }}
        >
          <Stack
            spacing={1.5}
            sx={{
              p: 2,
              borderRadius: 4,
              border: '1px solid rgba(23, 55, 48, 0.1)',
              backgroundColor: 'rgba(255,255,255,0.9)',
              boxShadow: '0 18px 36px rgba(17, 38, 34, 0.08)',
            }}
          >
            <Stack direction={{ xs: 'column', lg: 'row' }} spacing={1.5} sx={{ justifyContent: 'space-between', alignItems: { lg: 'center' } }}>
              <Stack spacing={0.5}>
                <Typography variant="subtitle2">Next step</Typography>
                <Typography color="text.secondary">{actionHint}</Typography>
              </Stack>
              {!isCreateRoute && selectedEvent ? <Chip label={isDirty ? 'Unsaved edits' : 'Ready to submit'} color={isDirty ? 'warning' : 'success'} variant="outlined" /> : null}
            </Stack>
            <Stack direction={{ xs: 'column', md: 'row' }} spacing={1.5}>
              {isCreateRoute ? (
                <Button type="submit" variant="contained" startIcon={<AddRounded />} disabled={createPending}>
                  Create draft
                </Button>
              ) : null}

              {!isCreateRoute && selectedEvent ? (
                <Button
                  type="submit"
                  variant="contained"
                  startIcon={<EditRounded />}
                  disabled={!canMutateSelectedEvent || updatePending}
                >
                  Save changes
                </Button>
              ) : null}

              {!isCreateRoute && selectedEvent ? (
                <Button
                  type="button"
                  variant="outlined"
                  startIcon={<PublishRounded />}
                  onClick={() => void onSubmitEvent()}
                  disabled={!canMutateSelectedEvent || submitPending || isDirty}
                >
                  Submit event
                </Button>
              ) : null}
            </Stack>
          </Stack>
        </Box>
      </Stack>
    </CardContent>
  )
}