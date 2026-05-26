import { httpClient } from '../../../shared/api/httpClient'
import type { SpringPage } from '../../../shared/api/springPage'

export type EventReportStatus = 'DRAFT' | 'SUBMITTED' | 'UNDER_REVIEW' | 'SENT_BACK' | 'APPROVED' | 'REJECTED'

export type WorkflowReportStatus = 'SUBMITTED' | 'UNDER_REVIEW' | 'SENT_BACK' | 'APPROVED' | 'REJECTED'

export type EventReport = {
  eventId: string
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
  status: EventReportStatus
  workflowId: string | null
  workflowStatus: WorkflowReportStatus | null
  submissionCount: number
  attachmentCount: number
  submittedAt: string | null
  lastWorkflowActionAt: string | null
  createdAt: string
  updatedAt: string
}

export type ListEventReportsParams = {
  page: number
  size: number
  from?: string
  to?: string
  unitId?: string
  equipmentId?: string
  status?: EventReportStatus | 'ALL'
  minBurnedVolume?: string
  maxBurnedVolume?: string
}

function buildReportParams(params: ListEventReportsParams) {
  return {
    page: params.page,
    size: params.size,
    ...(params.from ? { from: params.from } : {}),
    ...(params.to ? { to: params.to } : {}),
    ...(params.unitId ? { unitId: params.unitId } : {}),
    ...(params.equipmentId ? { equipmentId: params.equipmentId } : {}),
    ...(params.status && params.status !== 'ALL' ? { status: params.status } : {}),
    ...(params.minBurnedVolume ? { minBurnedVolume: params.minBurnedVolume } : {}),
    ...(params.maxBurnedVolume ? { maxBurnedVolume: params.maxBurnedVolume } : {}),
  }
}

export async function listEventReports(params: ListEventReportsParams) {
  const response = await httpClient.get<SpringPage<EventReport>>('/reports/events', {
    params: buildReportParams(params),
  })

  return response.data
}

async function exportReport(path: string, params: ListEventReportsParams) {
  const response = await httpClient.get<Blob>(path, {
    params: buildReportParams(params),
    responseType: 'blob',
  })

  return response.data
}

export function exportEventReportsCsv(params: ListEventReportsParams) {
  return exportReport('/reports/events/export.csv', params)
}

export function exportEventReportsPdf(params: ListEventReportsParams) {
  return exportReport('/reports/events/export.pdf', params)
}