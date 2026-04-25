import request from './request'

export const getResourceList = (params) => request.get('/resource/list', { params })
export const getResourceDetail = (id) => request.get(`/resource/detail/${id}`)
export const getCategoryList = () => request.get('/category/list')
export const getSystemConfig = () => request.get('/system/config')
