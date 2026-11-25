/**
 * 认证相关 API
 * 包含登录、注册、获取用户信息等接口
 */
import request from './request'

/** 用户登录 */
export function login(data) {
  return request.post('/auth/login', data)
}

/** 用户注册 */
export function register(data) {
  return request.post('/auth/register', data)
}

/** 获取当前用户信息 */
export function getUserInfo() {
  return request.get('/sys-user/info')
}

/** 获取当前用户菜单列表 */
export function getUserMenus() {
  return request.get('/sys-menu/user-menus')
}

/** 修改个人信息 */
export function updateProfile(data) {
  return request.put('/sys-user/update', data)
}

/** 修改密码 */
export function changePassword(data) {
  return request.put('/sys-user/password', data)
}

/** 上传头像 */
export function uploadAvatar(data) {
  return request.post('/sys-user/avatar', data)
}
