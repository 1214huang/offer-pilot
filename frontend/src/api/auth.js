// 登录注册相关接口
import http from './http'

export const login = (data) => http.post('/auth/login', data)

export const register = (data) => http.post('/auth/register', data)

export const getMe = () => http.get('/auth/me')

export const updateSkills = (skills) => http.put('/auth/skills', { skills })
