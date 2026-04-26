import request from '@/utils/request'

export function getOrderList() {
  return request({
    url: '/orders',
    method: 'get'
  })
}

export function getOrderDetail(orderNo) {
  return request({
    url: `/orders/${orderNo}`,
    method: 'get'
  })
}

export function getOrderItems(orderNo) {
  return request({
    url: `/orders/${orderNo}/items`,
    method: 'get'
  })
}

export function createOrder(data) {
  return request({
    url: '/orders',
    method: 'post',
    data
  })
}

export function payOrder(orderNo) {
  return request({
    url: `/orders/${orderNo}/pay`,
    method: 'post'
  })
}

export function shipOrder(orderNo) {
  return request({
    url: `/orders/${orderNo}/ship`,
    method: 'post'
  })
}

export function deliverOrder(orderNo) {
  return request({
    url: `/orders/${orderNo}/deliver`,
    method: 'post'
  })
}

export function completeOrder(orderNo) {
  return request({
    url: `/orders/${orderNo}/complete`,
    method: 'post'
  })
}
