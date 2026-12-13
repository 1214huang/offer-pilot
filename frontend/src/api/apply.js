// 投递记录与统计相关接口
import http from './http'

export const createApply = (data) => http.post('/apply', data)

export const listApply = (status) => http.get('/apply/list', { params: status == null ? {} : { status } })

export const updateApply = (id, data) => http.put(`/apply/${id}`, data)

export const deleteApply = (id) => http.delete(`/apply/${id}`)

export const getStats = () => http.get('/stat/summary')
