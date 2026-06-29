import request from './request'

export function fetchOrders(params) {
  return request.get('/order/orders', { params })
}

export function fetchOrderDetail(id) {
  return request.get(`/order/orders/${id}`)
}
