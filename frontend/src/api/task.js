import request from '@/utils/request'

export function executeTimeoutScan() {
  return request({
    url: '/tasks/timeout-scan',
    method: 'post'
  })
}

export function executeRefundRetry() {
  return request({
    url: '/tasks/refund-retry',
    method: 'post'
  })
}
