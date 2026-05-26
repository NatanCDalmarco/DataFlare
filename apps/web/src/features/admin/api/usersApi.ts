import { httpClient } from '../../../shared/api/httpClient'
import type { SpringPage } from '../../../shared/api/springPage'
import type { RoleName } from '../../auth/model/auth'

export type UserStatus = 'ACTIVE' | 'INACTIVE'

export type UserSummary = {
  id: string
  email: string
  displayName: string
  status: UserStatus
  roles: RoleName[]
  createdAt: string
  updatedAt: string
}

export type UserDetailResponse = {
  user: UserSummary
}

export type ListUsersParams = {
  page: number
  size: number
  search?: string
  status?: UserStatus | 'ALL'
  role?: RoleName | 'ALL'
}

export type CreateUserInput = {
  email: string
  displayName: string
  password: string
  status: UserStatus
  roles: RoleName[]
}

export type UpdateUserInput = {
  displayName: string
  status: UserStatus
  roles: RoleName[]
}

function buildUserQueryParams(params: ListUsersParams) {
  return {
    page: params.page,
    size: params.size,
    ...(params.search ? { search: params.search } : {}),
    ...(params.status && params.status !== 'ALL' ? { status: params.status } : {}),
    ...(params.role && params.role !== 'ALL' ? { role: params.role } : {}),
  }
}

export async function listUsers(params: ListUsersParams) {
  const response = await httpClient.get<SpringPage<UserSummary>>('/users', {
    params: buildUserQueryParams(params),
  })

  return response.data
}

export async function createUser(input: CreateUserInput) {
  const response = await httpClient.post<UserDetailResponse>('/users', {
    ...input,
    roles: [...input.roles],
  })

  return response.data.user
}

export async function updateUser(userId: string, input: UpdateUserInput) {
  const response = await httpClient.put<UserDetailResponse>(`/users/${userId}`, {
    ...input,
    roles: [...input.roles],
  })

  return response.data.user
}
