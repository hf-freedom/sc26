import request from '@/utils/request'

export function getAfterSaleList() {
  return request({
    url: '/aftersales',
    method: 'get'
  })
}

export function getAfterSaleDetail(afterSaleNo) {
  return request({
    url: `/aftersales/${afterSaleNo}`,
    method: 'get'
  })
}

export function applyAfterSale(data) {
  return request({
    url: '/aftersales/apply',
    method: 'post',
    data
  })
}

export function approveAfterSale(afterSaleNo, approvedAmount) {
  return request({
    url: `/aftersales/${afterSaleNo}/approve`,
    method: 'post',
    data: { approvedAmount }
  })
}

export function rejectAfterSale(afterSaleNo, rejectReason) {
  return request({
    url: `/aftersales/${afterSaleNo}/reject`,
    method: 'post',
    data: { rejectReason }
  })
}

export function userReturn(afterSaleNo, logisticsCompany, logisticsNo) {
  return request({
    url: `/aftersales/${afterSaleNo}/return`,
    method: 'post',
    data: { logisticsCompany, logisticsNo }
  })
}

export function merchantReceive(afterSaleNo, productStatus) {
  return request({
    url: `/aftersales/${afterSaleNo}/receive`,
    method: 'post',
    data: { productStatus }
  })
}
