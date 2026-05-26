import { httpClient } from '../../../shared/api/httpClient'
import type { SpringPage } from '../../../shared/api/springPage'

export type EventStatus = 'DRAFT' | 'SUBMITTED' | 'UNDER_REVIEW' | 'SENT_BACK' | 'APPROVED' | 'REJECTED'

export type FlaringEvent = {
  id: string
  unitId: string
  unitCode: string
  unitName: string
  equipmentId: string
  equipmentCode: string
  equipmentName: string
  reasonId: string
  reasonCode: string
  reasonName: string
  occurredAt: string
  burnedVolume: number
  description: string
  status: EventStatus
  createdByUserId: string
  updatedByUserId: string
  submittedByUserId: string | null
  submittedAt: string | null
  createdAt: string
  updatedAt: string
}

export type EventAttachment = {
  id: string
  eventId: string
  fileName: string
  fileExtension: string
  contentType: string
  sizeBytes: number
  versionNumber: number
  uploadedByUserId: string
  createdAt: string
}

export type ListEventsParams = {
  page: number
  size: number
  search?: string
  status?: EventStatus | 'ALL'
  unitId?: string
}

export type EventUpsertInput = {
  unitId: string
  equipmentId: string
  reasonId: string
  occurredAt: string
  burnedVolume: number
  description: string
}

type UploadAttachmentOptions = {
  onUploadProgress?: (progress: number | null) => void
}

export async function listEvents(params: ListEventsParams) {
  const response = await httpClient.get<SpringPage<FlaringEvent>>('/events', {
    params: {
      page: params.page,
      size: params.size,
      ...(params.search ? { search: params.search } : {}),
      ...(params.status && params.status !== 'ALL' ? { status: params.status } : {}),
      ...(params.unitId ? { unitId: params.unitId } : {}),
    },
  })

  return response.data
}

export async function getEvent(eventId: string) {
  const response = await httpClient.get<FlaringEvent>(`/events/${eventId}`)
  return response.data
}

export async function createEvent(input: EventUpsertInput) {
  const response = await httpClient.post<FlaringEvent>('/events', input)
  return response.data
}

export async function updateEvent(eventId: string, input: EventUpsertInput) {
  const response = await httpClient.put<FlaringEvent>(`/events/${eventId}`, input)
  return response.data
}

export async function submitEvent(eventId: string) {
  const response = await httpClient.post<FlaringEvent>(`/events/${eventId}/submit`)
  return response.data
}

export async function listEventAttachments(eventId: string) {
  const response = await httpClient.get<EventAttachment[]>(`/events/${eventId}/attachments`)
  return response.data
}

export async function uploadEventAttachment(eventId: string, file: File, options?: UploadAttachmentOptions) {
  const formData = new FormData()
  formData.append('file', file)

  const response = await httpClient.post<EventAttachment>(`/events/${eventId}/attachments`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
    onUploadProgress: (progressEvent) => {
      const total = progressEvent.total ?? file.size
      if (!total) {
        options?.onUploadProgress?.(null)
        return
      }

      options?.onUploadProgress?.(Math.round((progressEvent.loaded / total) * 100))
    },
  })

  return response.data
}