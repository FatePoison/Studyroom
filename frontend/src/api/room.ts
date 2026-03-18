import request from '@/utils/request'

export interface StudyRoom {
  id: number
  roomName: string
  building: string
  campus: string
  floor: number
  capacity: number
  hasAc: boolean
  hasPower: boolean
  hasWifi: boolean
  hasQuietZone: boolean
  latitude: number
  longitude: number
  status: number
}

export interface RoomRecommend {
  roomId: number
  roomName: string
  building: string
  campus: string
  floor: number
  capacity: number
  hasAc: boolean
  hasPower: boolean
  hasWifi: boolean
  hasQuietZone: boolean
  latitude: number
  longitude: number
  distance: number
  score: number
  scoreDetail: string
  occupancyRate: number
}

export interface RecommendParams {
  latitude?: number
  longitude?: number
  dayOfWeek: number
  section: number
  week: number
}

// 获取所有自习室
export const getAllRooms = () => {
  return request.get('/rooms')
}

// 获取自习室详情
export const getRoomDetail = (id: number) => {
  return request.get(`/rooms/${id}`)
}

// 查询空闲教室
export const getAvailableRooms = (params: {
  dayOfWeek: number
  section: number
  week: number
  campus?: string
}) => {
  return request.get('/rooms/available', { params })
}

// 智能推荐自习室
export const recommendRooms = (params: RecommendParams) => {
  return request.get('/rooms/recommend', { params })
}

// 获取教室排课
export const getRoomSchedule = (id: number, dayOfWeek: number) => {
  return request.get(`/rooms/${id}/schedule`, { params: { dayOfWeek } })
}

// 自习室使用率统计
export const getRoomUsageStats = () => {
  return request.get('/rooms/usage-stats')
}
