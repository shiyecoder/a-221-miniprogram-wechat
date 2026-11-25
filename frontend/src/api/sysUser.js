/**
 * 系统用户 API
 * 仅包含当前登录用户的信息管理接口
 * 注意：后端 SysUserController 不提供列表/新增/删除等管理接口
 */
import request from './request'

/** 获取当前登录用户信息 */
export function getUserInfo() {
  return request.get('/sys-user/info')
}

/** 修改用户信息 */
export function updateUser(data) {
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
