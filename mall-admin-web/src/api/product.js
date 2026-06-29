import request from './request'

export function fetchProducts(params) {
  return request.get('/product/products', { params })
}

export function fetchProductDetail(id) {
  return request.get(`/product/products/${id}`)
}

export function createProduct(data) {
  return request.post('/product/products', data)
}

export function updateProduct(id, data) {
  return request.put(`/product/products/${id}`, data)
}

export function fetchCategories() {
  return request.get('/product/categories')
}
