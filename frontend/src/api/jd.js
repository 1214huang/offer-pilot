// JD 匹配相关接口
import http from './http'

export const matchJd = (data) => http.post('/jd/match', data)

export const getJdHistory = () => http.get('/jd/history')
