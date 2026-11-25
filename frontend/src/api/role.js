/**
 * 角色管理 API
 * 包含角色的增删改查和菜单分配
 */
import request from './request'

/** 获取角色列表（分页） */
export function getRoleList(params) {
  return request.get('/sys-role/list', { params })
}

/** 新增角色 */
export function addRole(data) {
  return request.post('/sys-role/save', data)
}

/** 编辑角色 */
export function updateRole(data) {
  return request.put('/sys-role/update', data)
}

/** 删除角色 */
export function deleteRole(id) {
  return request.delete(`/sys-role/${id}`)
}

/** 获取角色已分配的菜单ID列表 */
export function getRoleMenus(roleId) {
  return request.get(`/sys-role/${roleId}/menus`)
}

/** 保存角色菜单分配 */
export function saveRoleMenus(roleId, menuIds) {
  return request.post('/sys-role/assign-menus', { roleId, menuIds })
}
