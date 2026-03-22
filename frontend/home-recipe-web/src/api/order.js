import request from '@/utils/request'

export function createOrder(data) {
  return request.post('/orders', data)
}

export function getOrders(params) {
  return request.get('/orders', { params })
}

export function getTodayOrders() {
  return request.get('/orders/today')
}

export function getOrderById(id) {
  return request.get(`/orders/${id}`)
}

export function updateOrderStatus(id, status) {
  return request.patch(`/orders/${id}/status`, null, { params: { status } })
}

export function getDashboardStats() {
  return request.get('/orders/stats')
}
