import http from './http'

// 简历诊断：简历正文 + 可选目标岗位/岗位描述
export const optimizeResume = (payload) => http.post('/resume/optimize', payload)
