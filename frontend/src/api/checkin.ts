import request from '@/utils/request'

// 签到
export const checkIn = (roomId: number) => {
  return request.post('/checkin', { roomId })
}

// 签退
export const checkOut = () => {
  return request.post('/checkout')
}

// 获取当前签到状态
export const getCurrentCheckIn = () => {
  return request.get('/checkin/current')
}

// 获取学习统计
export const getStudyStats = (days: number = 30) => {
  return request.get('/stats/study-time', { params: { days } })
}
