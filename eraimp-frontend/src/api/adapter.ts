import request from '@/utils/request'
import type { Adapter, AdapterQuery } from '@/types/adapter'
import type { PageResult } from '@/types/common'

export const getAdaptersApi = (params: AdapterQuery): Promise<PageResult<Adapter>> => {
  return request.get('/v1/adapters', { params })
}

export const getAdapterApi = (id: number): Promise<Adapter> => {
  return request.get(`/v1/adapters/${id}`)
}

export const addAdapterApi = (data: Partial<Adapter>): Promise<Adapter> => {
  return request.post('/v1/adapters', data)
}

export const updateAdapterApi = (id: number, data: Partial<Adapter>): Promise<Adapter> => {
  return request.put(`/v1/adapters/${id}`, data)
}

export const deleteAdapterApi = (id: number): Promise<void> => {
  return request.delete(`/v1/adapters/${id}`)
}

export const uploadAdapterFileApi = (id: number, file: File): Promise<Adapter> => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post(`/v1/adapters/${id}/upload`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const downloadAdapterFileApi = (id: number): string => {
  return `/api/v1/adapters/${id}/download`
}

export const updateAdapterStatusApi = (id: number, status: string): Promise<void> => {
  return request.put(`/v1/adapters/${id}/status`, { status })
}

export const getEnabledAdaptersApi = (): Promise<Adapter[]> => {
  return request.get('/v1/adapters/enabled')
}
