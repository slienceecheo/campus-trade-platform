import request from './request'

export function createOrderAPI(goodsId) {
  return request.post('/order/create', { goodsId })
}

export function confirmOrderAPI(orderId) {
  return request.put(`/order/${orderId}/confirm`)
}

export function cancelOrderAPI(orderId) {
  return request.put(`/order/${orderId}/cancel`)
}

export function getMyOrdersAPI(role, page, size) {
  return request.get('/order/my', { params: { role, page, size } })
}

export function getOrderDetailAPI(orderId) {
  return request.get(`/order/${orderId}`)
}
