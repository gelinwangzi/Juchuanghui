import request from './request'

export const sendCode = (phone) => request.get('/sms/sendSMS', { params: { mobile: phone } })
export const login = (phone, code) => request.post('/user/login', null, { params: { phone, code } })
export const getUserInfo = () => request.get('/user/info')
export const visitResource = (id) => request.post(`/resource/visit/${id}`)
export const downloadResource = (id) => request.post(`/resource/download/${id}`)
