import request from './request'

export function getBannerList(params) {
  return request.get('/banner/list', { params })
}

export function addBanner(data) {
  return request.post('/banner/save', data)
}

export function updateBanner(data) {
  return request.put('/banner/update', data)
}

export function updateBannerStatus(data) {
  return request.put('/banner/status', data)
}

export function deleteBanner(id) {
  return request.delete(`/banner/${id}`)
}
