import request from '@/utils/request'
import type { Device, DeviceQuery } from '@/types/device'
import type { PageResult } from '@/types/common'

export const getDevicesApi = (params: DeviceQuery): Promise<PageResult<Device>> => {
  return request.get('/v1/devices', { params })
}

export const getDeviceApi = (id: number): Promise<Device> => {
  return request.get(`/v1/devices/${id}`)
}

export const addDeviceApi = (data: Partial<Device>): Promise<Device> => {
  return request.post('/v1/devices', data)
}

export const updateDeviceApi = (id: number, data: Partial<Device>): Promise<Device> => {
  return request.put(`/v1/devices/${id}`, data)
}

export const deleteDeviceApi = (id: number): Promise<void> => {
  return request.delete(`/v1/devices/${id}`)
}
