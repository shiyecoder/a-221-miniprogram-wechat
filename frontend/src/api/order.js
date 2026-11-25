/**
 * 订单管理 API
 * 包含订单列表查询、订单状态流转
 */
import request from './request'

/** 获取订单列表（分页） */
export function getOrderList(params) {
  return request.get('/order/list', { params })
}

/** 获取订单详情 */
export function getOrderDetail(id) {
  return request.get(`/order/${id}`)
}

/**
 * 更新订单状态（通用方法）
 * @param {Object} data - { id: 订单ID, status: 目标状态 }
 * 状态值：0=待支付, 1=待接单, 2=制作中, 3=配送中, 4=已完成, 5=已取消
 */
export function updateOrderStatus(data) {
  return request.put('/order/status', data)
}

/** 接单（状态改为制作中） */
export function acceptOrder(id) {
  return request.put('/order/status', { id, status: 2 })
}

/** 开始配送 */
export function startDelivery(id) {
  return request.put('/order/status', { id, status: 3 })
}

/** 完成订单 */
export function completeOrder(id) {
  return request.put('/order/status', { id, status: 4 })
}

/** 取消订单 */
export function cancelOrder(id) {
  return request.put('/order/status', { id, status: 5 })
}
