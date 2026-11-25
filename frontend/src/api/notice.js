/**
 * 公告管理 API
 * 包含公告的增删改查
 */
import request from './request'

/** 获取公告列表（分页） */
export function getNoticeList(params) {
  return request.get('/notice/list', { params })
}

/** 新增公告 */
export function addNotice(data) {
  return request.post('/notice/save', data)
}

/** 编辑公告 */
export function updateNotice(data) {
  return request.put('/notice/update', data)
}

/** 删除公告 */
export function deleteNotice(id) {
  return request.delete(`/notice/${id}`)
}
