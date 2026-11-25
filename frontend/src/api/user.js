/**
 * 用户管理 API
 * 包含系统用户列表（含角色）、微信用户列表、启用/禁用
 */
import request from './request'

/** 获取系统用户列表（分页，支持角色筛选） */
export function getSysUserList(params) {
  return request.get('/sys-user/list', { params })
}

/** 切换系统用户状态 */
export function toggleSysUserStatus(id, status) {
  return request.put('/sys-user/status', { id, status })
}

/** 获取所有角色列表（用于筛选下拉框） */
export function getRoleList() {
  return request.get('/sys-role/list')
}

/** 获取微信用户列表（分页） */
export function getUserList(params) {
  return request.get('/wx-user/list', { params })
}

/** 获取微信用户详情 */
export function getUserDetail(id) {
  return request.get(`/wx-user/${id}`)
}

/** 启用/禁用微信用户 */
export function toggleUserStatus(id, status) {
  return request.put('/wx-user/status', { id, status })
}

/** 获取用户订单列表 */
export function getUserOrders(userId, params) {
  return request.get(`/wx-user/${userId}/orders`, { params })
}
