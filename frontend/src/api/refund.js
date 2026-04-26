import request from '@/utils/request'

export function getRefundList() {
  return request({
    url: '/refunds',
    method: 'get'
  })
}

export function getRefundDetail(refundNo) {
  return request({
    url: `/refunds/${refundNo}`,
    method: 'get'
  })
}

export function getFailedRefunds() {
  return request({
    url: '/refunds/failed',
    method: 'get'
  })
}

export function processRefund(afterSaleNo) {
  return request({
    url: `/refunds/process/${afterSaleNo}`,
    method: 'post'
  })
}

export function retryFailedRefunds() {
  return request({
    url: '/refunds/retry',
    method: 'post'
  })
}
