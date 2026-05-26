import { httpClient } from '../../../shared/api/httpClient'
import type { SpringPage } from '../../../shared/api/springPage'

export type AuditAggregateType = 'EVENT' | 'ATTACHMENT' | 'WORKFLOW'

export type AuditActionType =
  | 'EVENT_CREATED'
  | 'EVENT_UPDATED'
  | 'EVENT_SUBMITTED'
  | 'ATTACHMENT_REGISTERED'
  | 'WORKFLOW_REVIEW_STARTED'
  | 'WORKFLOW_SENT_BACK'
  | 'WORKFLOW_APPROVED'
  | 'WORKFLOW_REJECTED'

export type AuditSourceModule = 'EVENT' | 'WORKFLOW'

export type AuditRecord = {
  id: string
  sourceModule: AuditSourceModule
  actionType: AuditActionType
  aggregateType: AuditAggregateType
  aggregateId: string
  actorUserId: string
  actorDisplayName: string
  actorEmail: string
  correlationId: string | null
  payload: Record<string, unknown>
  occurredAt: string
  recordedAt: string
}

export type ListAuditRecordsParams = {
  page: number
  size: number
  aggregateType?: AuditAggregateType | 'ALL'
  aggregateId?: string
  actorUserId?: string
  from?: string
  to?: string
  sourceModule?: AuditSourceModule | 'ALL'
  actionType?: AuditActionType | 'ALL'
}

export async function listAuditRecords(params: ListAuditRecordsParams) {
  const response = await httpClient.get<SpringPage<AuditRecord>>('/audit', {
    params: {
      page: params.page,
      size: params.size,
      ...(params.aggregateType && params.aggregateType !== 'ALL' ? { aggregateType: params.aggregateType } : {}),
      ...(params.aggregateId ? { aggregateId: params.aggregateId } : {}),
      ...(params.actorUserId ? { actorUserId: params.actorUserId } : {}),
      ...(params.from ? { from: params.from } : {}),
      ...(params.to ? { to: params.to } : {}),
      ...(params.sourceModule && params.sourceModule !== 'ALL' ? { sourceModule: params.sourceModule } : {}),
      ...(params.actionType && params.actionType !== 'ALL' ? { actionType: params.actionType } : {}),
    },
  })

  return response.data
}