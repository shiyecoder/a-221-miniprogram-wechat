/**
 * 优惠券管理 API
 * 包含优惠券的增删改查
 */
import request from './request'

/** 获取优惠券列表（分页） */
export function getCouponList(params) {
  return request.get('/coupon/list', { params })
}

/** 新增优惠券 */
export function addCoupon(data) {
  return request.post('/coupon/save', data)
}

/** 编辑优惠券 */
export function updateCoupon(data) {
  return request.put('/coupon/update', data)
}

/** 启用/停用优惠券 */
export function updateCouponStatus(data) {
  return request.put('/coupon/status', data)
}

/** 删除优惠券 */
export function deleteCoupon(id) {
  return request.delete(`/coupon/${id}`)
}
