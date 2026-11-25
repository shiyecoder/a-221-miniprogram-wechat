/**
 * 仪表盘 API
 * 获取首页统计数据和图表数据
 */
import request from './request'

/** 获取统计卡片数据（今日订单数、今日营收、总用户数、总商家数） */
export function getOverview() {
  return request.get('/dashboard/overview')
}

/** 获取今日订单趋势（折线图） */
export function getOrderTrend() {
  return request.get('/dashboard/order-trend')
}

/** 获取本周营收数据（柱状图） */
export function getWeeklyRevenue() {
  return request.get('/dashboard/weekly-revenue')
}

/** 获取分类销量分布（饼图） */
export function getCategorySales() {
  return request.get('/dashboard/category-sales')
}

/** 获取订单状态分布（环形图） */
export function getOrderStatus() {
  return request.get('/dashboard/order-status')
}

/** 获取热销菜品 TOP10（横向柱状图） */
export function getHotFoods() {
  return request.get('/dashboard/hot-foods')
}

/** 获取用户增长趋势（面积图） */
export function getUserGrowth() {
  return request.get('/dashboard/user-growth')
}

/** 商家端：获取概览统计 */
export function getMerchantOverview() {
  return request.get('/dashboard/merchant/overview')
}

/** 商家端：今日订单趋势 */
export function getMerchantOrderTrend() {
  return request.get('/dashboard/merchant/order-trend')
}

/** 商家端：本周营收 */
export function getMerchantWeeklyRevenue() {
  return request.get('/dashboard/merchant/weekly-revenue')
}

/** 商家端：分类销量 */
export function getMerchantCategorySales() {
  return request.get('/dashboard/merchant/category-sales')
}

/** 商家端：订单状态分布 */
export function getMerchantOrderStatus() {
  return request.get('/dashboard/merchant/order-status')
}

/** 商家端：热销菜品 */
export function getMerchantHotFoods() {
  return request.get('/dashboard/merchant/hot-foods')
}

/** 商家端：最新评价 */
export function getMerchantRecentReviews() {
  return request.get('/dashboard/merchant/recent-reviews')
}
