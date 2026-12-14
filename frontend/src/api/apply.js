// 投递记录与统计相关接口
import http from './http'

export const createApply = (data) => http.post('/apply', data)

export const listApply = (status, keyword) => {
  const params = {}
  if (status != null) params.status = status
  if (keyword) params.keyword = keyword
  return http.get('/apply/list', { params })
}

export const updateApply = (id, data) => http.put(`/apply/${id}`, data)

export const deleteApply = (id) => http.delete(`/apply/${id}`)

export const getStats = () => http.get('/stat/summary')
