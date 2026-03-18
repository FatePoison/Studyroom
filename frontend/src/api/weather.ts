import request from '@/utils/request'

// 获取天气信息
export const getWeather = (longitude: number, latitude: number) => {
  return request.get('/weather', { params: { longitude, latitude } })
}
