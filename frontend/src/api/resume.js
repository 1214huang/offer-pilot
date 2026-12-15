import http from './http'

// 简历诊断：简历正文 + 可选目标岗位/招聘要求
export const optimizeResume = (payload) => http.post('/resume/optimize', payload)

// 诊断历史：列表 / 回看 / 删除
export const getResumeHistory = () => http.get('/resume/history')

export const getResumeHistoryDetail = (id) => http.get(`/resume/history/${id}`)

export const deleteResumeHistory = (id) => http.delete(`/resume/history/${id}`)
