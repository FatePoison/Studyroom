import request from '@/utils/request'

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  realName?: string
  studentId?: string
  email?: string
  campus?: string
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  realName: string
  avatar: string
}

// 登录
export const login = (data: LoginRequest) => {
  return request.post('/auth/login', data)
}

// 注册
export const register = (data: RegisterRequest) => {
  return request.post('/auth/register', data)
}
