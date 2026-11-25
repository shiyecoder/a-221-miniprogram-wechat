/**
 * 评价管理 API
 * 包含评价列表查询和商家回复
 */
import request from './request'

/** 获取评价列表（分页） */
export function getReviewList(params) {
  return request.get('/review/list', { params })
}

/** 回复评价 */
export function replyReview(data) {
  return request.post('/review/reply', data)
}

/** 删除评价 */
export function deleteReview(id) {
  return request.delete(`/review/${id}`)
}
