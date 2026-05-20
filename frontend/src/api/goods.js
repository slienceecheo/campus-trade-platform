import request from './request'

export function getGoodsList(params) {
  return request.get('/goods/list', { params })
}

export function getGoodsDetail(id) {
  return request.get(`/goods/detail/${id}`)
}

export function publishGoods(data) {
  return request.post('/goods/publish', data)
}

export function deleteGoods(id) {
  return request.delete(`/goods/${id}`)
}

export function getMyGoods(params) {
  return request.get('/goods/my', { params })
}

export function searchGoods(params) {
  return request.get('/goods/search', { params })
}

export function getGoodsListAPI(page = 1, size = 10, category = '') {
  const params = { page, size }
  if (category) params.category = category
  return request.get('/goods/list', { params })
}

export function searchGoodsAPI(keyword, category = '', page = 1, size = 10) {
  const params = { keyword, page, size }
  if (category) params.category = category
  return request.get('/goods/search', { params })
}

export function uploadGoodsImage(data) {
  return request.post('/goods/upload', data)
}

export function uploadImagesAPI(files) {
  const formData = new FormData()
  for (const file of files) {
    formData.append('files', file)
  }
  return request.post('/goods/upload', formData)
}

export function updateGoodsStatusAPI(id, status) {
  return request.put(`/goods/${id}/status`, { status })
}
