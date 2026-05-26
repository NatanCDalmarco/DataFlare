import { z } from 'zod'
import type { EventStatus, EventUpsertInput, FlaringEvent } from './api/eventsApi'

export const eventStatusFilters: Array<EventStatus | 'ALL'> = ['ALL', 'DRAFT', 'SENT_BACK', 'SUBMITTED', 'UNDER_REVIEW', 'APPROVED', 'REJECTED']
export const editableStatuses: EventStatus[] = ['DRAFT', 'SENT_BACK']
export const allowedAttachmentExtensions = ['pdf', 'png', 'jpg', 'jpeg', 'xlsx', 'csv']
export const maxAttachmentSizeBytes = 20 * 1024 * 1024

export const eventFormSchema = z.object({
  unitId: z.string().uuid('Select an operational unit.'),
  equipmentId: z.string().uuid('Select an equipment item.'),
  reasonId: z.string().uuid('Select a flaring reason.'),
  occurredAt: z.string().trim().min(1, 'Provide the occurrence date and time.'),
  burnedVolume: z
    .string()
    .trim()
    .min(1, 'Provide the burned volume.')
    .refine((value) => Number(value) >= 0.001, 'Burned volume must be at least 0.001.'),
  description: z.string().trim().min(1, 'Provide an event description.').max(2000, 'Description must have at most 2000 characters.'),
})

export type EventFormValues = z.infer<typeof eventFormSchema>

export const emptyFormValues: EventFormValues = {
  unitId: '',
  equipmentId: '',
  reasonId: '',
  occurredAt: '',
  burnedVolume: '',
  description: '',
}

export function toEventFormValues(event: FlaringEvent | null): EventFormValues {
  if (!event) {
    return emptyFormValues
  }

  return {
    unitId: event.unitId,
    equipmentId: event.equipmentId,
    reasonId: event.reasonId,
    occurredAt: new Date(event.occurredAt).toISOString().slice(0, 16),
    burnedVolume: String(event.burnedVolume),
    description: event.description,
  }
}

export function toEventUpsertInput(values: EventFormValues): EventUpsertInput {
  return {
    unitId: values.unitId,
    equipmentId: values.equipmentId,
    reasonId: values.reasonId,
    occurredAt: new Date(values.occurredAt).toISOString(),
    burnedVolume: Number(values.burnedVolume),
    description: values.description.trim(),
  }
}

export function isEditableStatus(status: EventStatus) {
  return editableStatuses.includes(status)
}

export function needsWorkflowContext(status: EventStatus | null | undefined) {
  return Boolean(status && status !== 'DRAFT')
}

export function formatDateTime(value: string | null) {
  if (!value) {
    return 'Not yet submitted'
  }

  return new Date(value).toLocaleString()
}

export function formatFileSize(sizeBytes: number) {
  if (sizeBytes < 1024) {
    return `${sizeBytes} B`
  }

  if (sizeBytes < 1024 * 1024) {
    return `${(sizeBytes / 1024).toFixed(1)} KB`
  }

  return `${(sizeBytes / (1024 * 1024)).toFixed(1)} MB`
}

export function validateAttachment(file: File) {
  const extension = file.name.includes('.') ? file.name.split('.').pop()?.toLowerCase() ?? '' : ''

  if (!allowedAttachmentExtensions.includes(extension)) {
    return `Allowed file types: ${allowedAttachmentExtensions.join(', ')}.`
  }

  if (file.size > maxAttachmentSizeBytes) {
    return 'Attachment exceeds the 20 MB maximum size.'
  }

  return null
}

export function includeCurrentOption<T extends { id: string }>(options: T[], currentOption: T | null) {
  if (!currentOption || options.some((option) => option.id === currentOption.id)) {
    return options
  }

  return [currentOption, ...options]
}