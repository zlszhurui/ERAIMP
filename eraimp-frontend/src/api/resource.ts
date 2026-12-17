import request from '@/utils/request'

export function getPathList(params: any) {
  return request({ url: '/v1/resource/paths', method: 'get', params })
}

export function createPath(data: any) {
  return request({ url: '/v1/resource/paths', method: 'post', data })
}

export function deletePath(id: number) {
  return request({ url: `/v1/resource/paths/${id}`, method: 'delete' })
}

export function getZoneList(params: any) {
  return request({ url: '/v1/resource/restricted-zones', method: 'get', params })
}

export function createZone(data: any) {
  return request({ url: '/v1/resource/restricted-zones', method: 'post', data })
}

export function deleteZone(id: number) {
  return request({ url: `/v1/resource/restricted-zones/${id}`, method: 'delete' })
}
