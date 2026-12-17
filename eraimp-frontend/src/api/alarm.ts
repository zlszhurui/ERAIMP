import request from '@/utils/request'

export function getAlarmList(params: any) {
  return request({ url: '/v1/alarms', method: 'get', params })
}

export function getAlarmDetail(id: number) {
  return request({ url: `/api/v1/alarms/${id}`, method: 'get' })
}

export function acknowledgeAlarm(id: number) {
  return request({ url: `/api/v1/alarms/${id}/acknowledge`, method: 'put' })
}

export function resolveAlarm(id: number) {
  return request({ url: `/api/v1/alarms/${id}/resolve`, method: 'put' })
}

export function getAlarmRules() {
  return request({ url: '/v1/alarm-rules', method: 'get' })
}

export function createAlarmRule(data: any) {
  return request({ url: '/v1/alarm-rules', method: 'post', data })
}
