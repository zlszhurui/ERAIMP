import request from '@/utils/request'

export const getRobotHealthApi = (deviceId: number) => request.get(`/v1/robots/${deviceId}/health`)
export const getRobotStatusApi = (deviceId: number) => request.get(`/v1/robots/${deviceId}/status`)
export const getRobotBatteryApi = (deviceId: number) => request.get(`/v1/robots/${deviceId}/battery`)
export const getRobotLocationApi = (deviceId: number) => request.get(`/v1/robots/${deviceId}/location`)
export const getRobotInfoApi = (deviceId: number) => request.get(`/v1/robots/${deviceId}/info`)

export const controlActionApi = (deviceId: number, action: string, params?: Record<string, unknown>) =>
  request.post(`/v1/robots/${deviceId}/control/${action}`, params || {})

export const moveApi = (deviceId: number, x: number, y: number, theta: number = 0) =>
  request.post(`/v1/robots/${deviceId}/move`, { x, y, theta })

export const joystickApi = (deviceId: number, x: number, y: number) =>
  request.post(`/v1/robots/${deviceId}/joystick`, { x, y })

export const ttsApi = (deviceId: number, content: string) =>
  request.post(`/v1/robots/${deviceId}/tts`, { content })

export const navigateApi = (deviceId: number, mapId: string, target: { x: number; y: number; theta: number }) =>
  request.post(`/v1/robots/${deviceId}/navigate`, { map_id: mapId, target })

export const cancelNavigationApi = (deviceId: number) =>
  request.post(`/v1/robots/${deviceId}/navigate/cancel`, {})

export const startSlamApi = (deviceId: number, mapId: string) =>
  request.post(`/v1/robots/${deviceId}/slam/start`, { map_id: mapId })

export const completeSlamApi = (deviceId: number, mapId: string) =>
  request.post(`/v1/robots/${deviceId}/slam/complete`, { map_id: mapId })

export const cancelSlamApi = (deviceId: number) =>
  request.post(`/v1/robots/${deviceId}/slam/cancel`, {})

export const startPatrolApi = (deviceId: number) =>
  request.post(`/v1/robots/${deviceId}/patrol/start`, {})

export const stopPatrolApi = (deviceId: number) =>
  request.post(`/v1/robots/${deviceId}/patrol/stop`, {})

export const setRgbLightApi = (deviceId: number, params: Record<string, unknown>) =>
  request.post(`/v1/robots/${deviceId}/rgb`, params)

export const setHeadlightApi = (deviceId: number, brightness: number) =>
  request.post(`/v1/robots/${deviceId}/headlight`, { brightness })

export const playExpressionApi = (deviceId: number, videoPath: string) =>
  request.post(`/v1/robots/${deviceId}/expression`, { video_path: videoPath })
