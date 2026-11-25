/**
 * 菜单管理 API
 * 包含系统菜单的增删改查
 */
import request from './request'

/** 获取菜单列表（树形） */
export function getMenuList() {
  return request.get('/sys-menu/list')
}

/** 新增菜单 */
export function addMenu(data) {
  return request.post('/sys-menu/save', data)
}

/** 编辑菜单 */
export function updateMenu(data) {
  return request.put('/sys-menu/update', data)
}

/** 删除菜单 */
export function deleteMenu(id) {
  return request.delete(`/sys-menu/${id}`)
}

/** 获取所有菜单（用于角色分配） */
export function getAllMenus() {
  return request.get('/sys-menu/list')
}

/** 获取当前用户菜单 */
export function getUserMenus() {
  return request.get('/sys-menu/user-menus')
}
