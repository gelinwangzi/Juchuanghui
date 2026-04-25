import request from './request'

export const adminLogin = (username, password) => request.post('/admin/login', null, { params: { username, password } })

export const getAdminInfo = () => request.get('/admin/info')

export const uploadImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}

export const uploadVideo = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/video', formData, { headers: { 'Content-Type': 'multipart/form-data' } })
}

// 工作台统计
export const getDashboard = () => request.get('/admin/dashboard')
export const getDailyStats = () => request.get('/admin/dashboard/daily')

// 资源管理
export const getResourcePage = (params) => request.get('/admin/resource/page', { params })
export const addResource = (data) => request.post('/admin/resource/add', data)
export const updateResource = (data) => request.put('/admin/resource/update', data)
export const deleteResource = (id) => request.delete(`/admin/resource/delete/${id}`)
export const updateResourceStatus = (data) => request.put('/admin/resource/updateStatus', data)
export const getResourceDetail = (id) => request.get(`/admin/resource/detail/${id}`)

// 分类管理
export const getCategoryPage = (params) => request.get('/admin/category/page', { params })
export const addCategory = (data) => request.post('/admin/category/add', data)
export const updateCategory = (data) => request.put('/admin/category/update', data)
export const deleteCategory = (id) => request.delete(`/admin/category/delete/${id}`)
export const updateCategoryName = (data) => request.put('/admin/category/updateName', data)

// 用户管理
export const getUserPage = (params) => request.get('/admin/user/page', { params })
export const updateUser = (data) => request.put('/admin/user/update', data)
export const activateMember = (data) => request.put('/admin/user/activateMember', data)
export const cancelMember = (data) => request.put('/admin/user/cancelMember', data)

// 系统配置
export const getSystemConfig = () => request.get('/admin/system/config')
export const updateSystemConfig = (data) => request.put('/admin/system/update', data)

// 会员记录
export const getMemberRecordPage = (params) => request.get('/admin/memberRecord/page', { params })

// 系统用户管理
export const getSystemUserPage = (params) => request.get('/admin/systemUser/page', { params })
export const addSystemUser = (data) => request.post('/admin/systemUser/add', data)
export const updateSystemUser = (data) => request.put('/admin/systemUser/update', data)
export const deleteSystemUser = (id) => request.delete(`/admin/systemUser/delete/${id}`)
