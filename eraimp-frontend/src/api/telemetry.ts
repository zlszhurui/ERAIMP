import request from '@/utils/request'

export interface TelemetryData {
  deviceId?: number
  deviceCode: string
  sensorType: string
  sensorData: Record<string, any>
  quality: string
  createdAt: string
}

export const getTelemetryApi = (deviceCode: string, limit = 20): Promise<TelemetryData[]> => {
  return request.get(`/v1/devices/${deviceCode}/telemetry`, { params: { limit } })
}

export const getTelemetryByTypeApi = (deviceCode: string, sensorType: string, limit = 50): Promise<TelemetryData[]> => {
  return request.get(`/v1/devices/${deviceCode}/telemetry/${sensorType}`, { params: { limit } })
}

export function createTelemetryWebSocket(deviceId: string | number): WebSocket {
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const host = window.location.hostname
  const port = '8090'
  return new WebSocket(`${protocol}//${host}:${port}/ws/device/${deviceId}/telemetry`)
}
