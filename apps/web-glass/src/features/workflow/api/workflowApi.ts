import { httpClient } from '../../../shared/api/httpClient'
import type { SpringPage } from '../../../shared/api/springPage'

export type WorkflowStatus = 'SUBMITTED' | 'UNDER_REVIEW' | 'SENT_BACK' | 'APPROVED' | 'REJECTED'

export type WorkflowActionType = 'SUBMITTED' | 'REVIEW_STARTED' | 'SENT_BACK' | 'APPROVED' | 'REJECTED'

export type WorkflowInboxItem = {
  eventId: string
  workflowId: string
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
  eventStatus: WorkflowStatus
  workflowStatus: WorkflowStatus
  submissionCount: number
  attachmentCount: number
  submittedAt: string | null
  lastWorkflowActionAt: string | null
  createdAt: string
  updatedAt: string
}

export type WorkflowDecision = {
  id: string
  actionType: WorkflowActionType
  fromStatus: WorkflowStatus | null
  toStatus: WorkflowStatus
  actorUserId: string
  actorDisplayName: string
  actorEmail: string
  justification: string
  createdAt: string
}

export type WorkflowDetail = {
  workflowId: string
  eventId: string
  status: WorkflowStatus
  submissionCount: number
  lastActionAt: string | null
  createdAt: string
  updatedAt: string
  decisions: WorkflowDecision[]
}

export type ListWorkflowInboxParams = {
  page: number
  size: number
  search?: string
  unitId?: string
  statuses?: WorkflowStatus[]
}

export async function listWorkflowInbox(params: ListWorkflowInboxParams) {
  const response = await httpClient.get<SpringPage<WorkflowInboxItem>>('/workflows', {
    params: {
      page: params.page,
      size: params.size,
      ...(params.search ? { search: params.search } : {}),
      ...(params.unitId ? { unitId: params.unitId } : {}),
      ...(params.statuses && params.statuses.length > 0 ? { status: params.statuses } : {}),
    },
    paramsSerializer: {
      indexes: null,
    },
  })

  return response.data
}

export async function getWorkflow(eventId: string) {
  const response = await httpClient.get<WorkflowDetail>(`/workflows/${eventId}`)
  return response.data
}

async function postWorkflowAction(path: string, justification: string) {
  const response = await httpClient.post<WorkflowDetail>(path, { justification })
  return response.data
}

export function startWorkflowReview(eventId: string, justification: string) {
  return postWorkflowAction(`/workflows/${eventId}/review`, justification)
}

export function sendBackWorkflow(eventId: string, justification: string) {
  return postWorkflowAction(`/workflows/${eventId}/send-back`, justification)
}

export function approveWorkflow(eventId: string, justification: string) {
  return postWorkflowAction(`/workflows/${eventId}/approve`, justification)
}

export function rejectWorkflow(eventId: string, justification: string) {
  return postWorkflowAction(`/workflows/${eventId}/reject`, justification)
}