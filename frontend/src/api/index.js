import request from './request'

// ---------- 登录与用户 ----------
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const logout = () => request.post('/auth/logout')
export const getMe = () => request.get('/auth/me')

// ---------- 分类 ----------
export const getCategories = () => request.get('/category/list')

// ---------- 商品 ----------
export const getItemPage = (params) => request.get('/item/page', { params })
export const getItemDetail = (id) => request.get(`/item/${id}`)
export const getMyItems = (params) => request.get('/item/mine', { params })
export const createItem = (data) => request.post('/item', data)
export const updateItem = (id, data) => request.put(`/item/${id}`, data)
export const deleteItem = (id) => request.delete(`/item/${id}`)
export const offShelfItem = (id) => request.put(`/item/${id}/off-shelf`)
export const onShelfItem = (id) => request.put(`/item/${id}/on-shelf`)

// ---------- 订单 ----------
export const createOrder = (data) => request.post('/order', data)
export const getPurchases = (params) => request.get('/order/purchases', { params })
export const getSales = (params) => request.get('/order/sales', { params })
export const getOrderDetail = (id) => request.get(`/order/${id}`)
export const completeOrder = (id) => request.put(`/order/${id}/complete`)
export const cancelOrder = (id) => request.put(`/order/${id}/cancel`)

// ---------- 统计 ----------
export const getOverview = () => request.get('/stats/overview')
export const getCategoryStats = () => request.get('/stats/category')
export const getMyStats = () => request.get('/stats/mine')

// ---------- 管理端 ----------
export const getAdminUsers = (params) => request.get('/admin/user/page', { params })
export const updateUserStatus = (id, status) => request.put(`/admin/user/${id}/status`, null, { params: { status } })
export const getAdminItems = (params) => request.get('/admin/item/page', { params })
export const adminOffShelf = (id) => request.put(`/admin/item/${id}/off-shelf`)
export const getAdminOrders = (params) => request.get('/admin/order/page', { params })

// ---------- 文件上传 ----------
export const uploadImage = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/file/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}
