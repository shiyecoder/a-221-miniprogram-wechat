/**
 * 全局时间格式化工具
 * 使用 dayjs 进行日期时间的统一格式化
 */
import dayjs from 'dayjs'

/**
 * 格式化日期时间为标准字符串
 * @param {string|Date|number} time - 需要格式化的时间值
 * @param {string} format - 格式化模板，默认 YYYY-MM-DD HH:mm:ss
 * @returns {string} 格式化后的时间字符串
 */
export function formatDateTime(time, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!time) return ''
  return dayjs(time).format(format)
}

/**
 * 格式化日期（不含时间）
 * @param {string|Date|number} time - 需要格式化的时间值
 * @returns {string} 格式化后的日期字符串
 */
export function formatDate(time) {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD')
}
