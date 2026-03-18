import request from '@/utils/request'

export interface UserProfile {
  id: number
  username: string
  realName: string
  studentId: string
  email: string
  campus: string
  avatar: string
}

export interface UserPreference {
  preferQuiet: boolean
  preferAc: boolean
  preferPower: boolean
  maxDistance: number
}

// 获取个人信息
export const getProfile = () => {
  return request.get('/user/profile')
}

// 更新个人信息
export const updateProfile = (data: Partial<UserProfile>) => {
  return request.put('/user/profile', data)
}

// 获取用户偏好
export const getPreference = () => {
  return request.get('/user/preference')
}

// 更新用户偏好
export const updatePreference = (data: UserPreference) => {
  return request.put('/user/preference', data)
}
