import request from '@/utils/request'

export function scoreCandidates(data: any) {
  return request({ url: '/v1/scheduling/candidates', method: 'post', data })
}

export function getWeightConfigs() {
  return request({ url: '/v1/scheduling/weights', method: 'get' })
}

export function updateWeight(id: number, data: any) {
  return request({ url: `/api/v1/scheduling/weights/${id}`, method: 'put', data })
}

export function getSchedulingRecords(params: any) {
  return request({ url: '/v1/scheduling/records', method: 'get', params })
}
