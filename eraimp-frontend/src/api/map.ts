import request from '@/utils/request'

export function getMapList(params: any) {
  return request({ url: '/v1/maps', method: 'get', params })
}

export function getMapDetail(id: number) {
  return request({ url: `/api/v1/maps/${id}`, method: 'get' })
}

export function createMap(data: any) {
  return request({ url: '/v1/maps', method: 'post', data })
}

export function updateMap(id: number, data: any) {
  return request({ url: `/api/v1/maps/${id}`, method: 'put', data })
}

export function deleteMap(id: number) {
  return request({ url: `/api/v1/maps/${id}`, method: 'delete' })
}

export function syncMap(id: number) {
  return request({ url: `/api/v1/maps/${id}/sync`, method: 'post' })
}

export function getMapPoints(id: number) {
  return request({ url: `/api/v1/maps/${id}/points`, method: 'get' })
}

export function addMapPoint(id: number, data: any) {
  return request({ url: `/api/v1/maps/${id}/points`, method: 'post', data })
}
