import request from '@/utils/request'
import type { LoginRequest, LoginResponse, UserInfo } from '@/types/auth'

export const loginApi = (data: LoginRequest): Promise<LoginResponse> => {
  return request.post('/v1/auth/login', data)
}

export const logoutApi = (): Promise<void> => {
  return request.post('/v1/auth/logout')
}

export const getUserInfoApi = (): Promise<UserInfo> => {
  return request.get('/v1/auth/info')
}
