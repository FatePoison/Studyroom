import request from '@/utils/request'

export interface Course {
  id?: number
  userId?: number
  courseName: string
  teacher?: string
  location?: string
  dayOfWeek: number
  startSection: number
  endSection: number
  startWeek?: number
  endWeek?: number
  color?: string
}

// 获取所有课程
export const getCourses = () => {
  return request.get('/courses')
}

// 获取某天课程
export const getCoursesByDay = (dayOfWeek: number) => {
  return request.get(`/courses/day/${dayOfWeek}`)
}

// 添加课程
export const addCourse = (data: Course) => {
  return request.post('/courses', data)
}

// 更新课程
export const updateCourse = (id: number, data: Course) => {
  return request.put(`/courses/${id}`, data)
}

// 删除课程
export const deleteCourse = (id: number) => {
  return request.delete(`/courses/${id}`)
}

// 批量导入课程
export const importCourses = (data: Course[]) => {
  return request.post('/courses/import', data)
}

// 获取空闲时间
export const getFreeTime = (week: number) => {
  return request.get('/courses/free-time', { params: { week } })
}
