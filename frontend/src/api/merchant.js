/**
 * 商家管理 API
 * 包含商家列表、审核、启用/禁用、店铺信息管理
 */
import request from './request'

/** 获取商家列表（分页） */
export function getMerchantList(params) {
  return request.get('/merchant/list', { params })
}

/** 获取商家详情 */
export function getMerchantDetail(id) {
  return request.get(`/merchant/${id}`)
}

/** 新增商家 */
export function addMerchant(data) {
  return request.post('/merchant/save', data)
}

/** 编辑商家 */
export function updateMerchant(data) {
  return request.put('/merchant/update', data)
}

/** 审核商家（通过/拒绝），使用状态变更接口 */
export function auditMerchant(data) {
  return request.put('/merchant/status', data)
}

/** 启用/禁用商家 */
export function toggleMerchantStatus(id, status) {
  return request.put('/merchant/status', { id, status })
}

/** 获取店铺信息（商家自己的） */
export function getShopInfo() {
  return request.get('/merchant/shop')
}

/** 更新店铺信息 */
export function updateShopInfo(data) {
  return request.put('/merchant/shop', data)
}
