import { httpClient } from '../../../shared/api/httpClient'
import type { SpringPage } from '../../../shared/api/springPage'

export type CatalogStatus = 'ACTIVE' | 'INACTIVE'

export type OperationalUnit = {
  id: string
  code: string
  name: string
  status: CatalogStatus
  createdAt: string
  updatedAt: string
}

export type Equipment = {
  id: string
  unitId: string
  unitCode: string
  unitName: string
  code: string
  name: string
  status: CatalogStatus
  createdAt: string
  updatedAt: string
}

export type Reason = {
  id: string
  code: string
  name: string
  description: string
  status: CatalogStatus
  createdAt: string
  updatedAt: string
}

export type ListCatalogParams = {
  page: number
  size: number
  search?: string
  status?: CatalogStatus | 'ALL'
}

export type ListEquipmentParams = ListCatalogParams & {
  unitId?: string | 'ALL'
}

export type OperationalUnitInput = {
  code: string
  name: string
  status: CatalogStatus
}

export type EquipmentInput = {
  unitId: string
  code: string
  name: string
  status: CatalogStatus
}

export type ReasonInput = {
  code: string
  name: string
  description: string
  status: CatalogStatus
}

function buildCatalogParams(params: ListCatalogParams) {
  return {
    page: params.page,
    size: params.size,
    ...(params.search ? { search: params.search } : {}),
    ...(params.status && params.status !== 'ALL' ? { status: params.status } : {}),
  }
}

export async function listUnits(params: ListCatalogParams) {
  const response = await httpClient.get<SpringPage<OperationalUnit>>('/catalog/units', {
    params: buildCatalogParams(params),
  })

  return response.data
}

export async function createUnit(input: OperationalUnitInput) {
  const response = await httpClient.post<OperationalUnit>('/catalog/units', input)
  return response.data
}

export async function updateUnit(unitId: string, input: OperationalUnitInput) {
  const response = await httpClient.put<OperationalUnit>(`/catalog/units/${unitId}`, input)
  return response.data
}

export async function listEquipment(params: ListEquipmentParams) {
  const response = await httpClient.get<SpringPage<Equipment>>('/catalog/equipment', {
    params: {
      ...buildCatalogParams(params),
      ...(params.unitId && params.unitId !== 'ALL' ? { unitId: params.unitId } : {}),
    },
  })

  return response.data
}

export async function createEquipment(input: EquipmentInput) {
  const response = await httpClient.post<Equipment>('/catalog/equipment', input)
  return response.data
}

export async function updateEquipment(equipmentId: string, input: EquipmentInput) {
  const response = await httpClient.put<Equipment>(`/catalog/equipment/${equipmentId}`, input)
  return response.data
}

export async function listReasons(params: ListCatalogParams) {
  const response = await httpClient.get<SpringPage<Reason>>('/catalog/reasons', {
    params: buildCatalogParams(params),
  })

  return response.data
}

export async function createReason(input: ReasonInput) {
  const response = await httpClient.post<Reason>('/catalog/reasons', input)
  return response.data
}

export async function updateReason(reasonId: string, input: ReasonInput) {
  const response = await httpClient.put<Reason>(`/catalog/reasons/${reasonId}`, input)
  return response.data
}
