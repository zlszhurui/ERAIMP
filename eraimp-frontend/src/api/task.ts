import request from '@/utils/request'

export function getTaskList(params: any) {
  return request({ url: '/v1/tasks', method: 'get', params })
}

export function getTaskDetail(id: number) {
  return request({ url: `/api/v1/tasks/${id}`, method: 'get' })
}

export function createTask(data: any) {
  return request({ url: '/v1/tasks', method: 'post', data })
}

export function updateTask(id: number, data: any) {
  return request({ url: `/api/v1/tasks/${id}`, method: 'put', data })
}

export function deleteTask(id: number) {
  return request({ url: `/api/v1/tasks/${id}`, method: 'delete' })
}

export function publishTask(id: number) {
  return request({ url: `/api/v1/tasks/${id}/publish`, method: 'post' })
}

export function startSimulation(data: any) {
  return request({ url: '/v1/simulations', method: 'post', data })
}

export function getSimulationResult(id: number) {
  return request({ url: `/api/v1/simulations/${id}`, method: 'get' })
}
