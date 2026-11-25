// util.js - 工具函数

/**
 * 格式化时间为 YYYY-MM-DD HH:mm:ss
 * @param {Date|string|number} date - 日期对象、时间戳或日期字符串
 * @returns {string}
 */
function formatTime(date) {
  if (!date) return ''
  if (typeof date === 'string' || typeof date === 'number') {
    date = new Date(date)
  }
  const year = date.getFullYear()
  const month = padZero(date.getMonth() + 1)
  const day = padZero(date.getDate())
  const hour = padZero(date.getHours())
  const minute = padZero(date.getMinutes())
  const second = padZero(date.getSeconds())
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`
}

/**
 * 格式化日期为 YYYY-MM-DD
 * @param {Date|string|number} date
 * @returns {string}
 */
function formatDate(date) {
  if (!date) return ''
  if (typeof date === 'string' || typeof date === 'number') {
    date = new Date(date)
  }
  const year = date.getFullYear()
  const month = padZero(date.getMonth() + 1)
  const day = padZero(date.getDate())
  return `${year}-${month}-${day}`
}

/**
 * 格式化价格，保留两位小数
 * @param {number|string} price
 * @returns {string}
 */
function formatPrice(price) {
  if (price === undefined || price === null || price === '') return '0.00'
  return Number(price).toFixed(2)
}

/**
 * 数字补零
 */
function padZero(n) {
  return n < 10 ? '0' + n : '' + n
}

module.exports = { formatTime, formatDate, formatPrice }
