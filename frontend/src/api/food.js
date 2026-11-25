/**
 * 菜品管理 API
 * 包含菜品分类和菜品列表的增删改查
 */
import request from './request'

/* ========== 菜品分类 ========== */

/** 获取菜品分类列表（分页） */
export function getCategoryList(params) {
  return request.get('/food-category/list', { params })
}

/** 获取所有分类（下拉选择用） */
export function getAllCategories(params) {
  return request.get('/food-category/all', { params })
}

/** 新增分类 */
export function addCategory(data) {
  return request.post('/food-category/save', data)
}

/** 编辑分类 */
export function updateCategory(data) {
  return request.put('/food-category/update', data)
}

/** 删除分类 */
export function deleteCategory(id) {
  return request.delete(`/food-category/${id}`)
}

/* ========== 菜品列表 ========== */

/** 获取菜品列表（分页） */
export function getFoodList(params) {
  return request.get('/food/list', { params })
}

/** 获取菜品详情 */
export function getFoodDetail(id) {
  return request.get(`/food/${id}`)
}

/** 新增菜品 */
export function addFood(data) {
  return request.post('/food/save', data)
}

/** 编辑菜品 */
export function updateFood(data) {
  return request.put('/food/update', data)
}

/** 删除菜品 */
export function deleteFood(id) {
  return request.delete(`/food/${id}`)
}

/** 切换菜品上下架状态 */
export function toggleFoodStatus(id, status) {
  return request.put('/food/status', { id, status })
}
