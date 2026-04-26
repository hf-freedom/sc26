import request from '@/utils/request'

export function getProductList() {
  return request({
    url: '/products',
    method: 'get'
  })
}

export function getProductDetail(id) {
  return request({
    url: `/products/${id}`,
    method: 'get'
  })
}

export function createProduct(data) {
  return request({
    url: '/products',
    method: 'post',
    data
  })
}

export function updateProduct(id, data) {
  return request({
    url: `/products/${id}`,
    method: 'put',
    data
  })
}

export function deactivateProduct(id) {
  return request({
    url: `/products/${id}/deactivate`,
    method: 'post'
  })
}
