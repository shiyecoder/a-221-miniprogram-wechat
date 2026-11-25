// request.js - 封装网络请求
const { getToken, clearLoginInfo } = require('./auth')

const app = getApp()

/**
 * 封装wx.request为Promise
 * @param {string} url - 请求路径（不含baseUrl）
 * @param {string} method - 请求方法
 * @param {object} data - 请求数据
 * @param {boolean} showLoading - 是否显示加载提示
 */
function request(url, method = 'GET', data = {}, showLoading = true) {
  return new Promise((resolve, reject) => {
    if (showLoading) {
      wx.showLoading({ title: '加载中...', mask: true })
    }

    const token = getToken()
    const header = {
      'Content-Type': 'application/json'
    }
    if (token) {
      header['Authorization'] = 'Bearer ' + token
    }

    wx.request({
      url: app.globalData.baseUrl + url,
      method: method,
      data: data,
      header: header,
      success(res) {
        if (showLoading) wx.hideLoading()

        if (res.statusCode === 200) {
          // 后端返回格式：{code: 200, data: ..., msg: ...}
          if (res.data.code === 200 || res.data.code === 0) {
            resolve(res.data)
          } else {
            wx.showToast({ title: res.data.msg || '请求失败', icon: 'none' })
            reject(res.data)
          }
        } else if (res.statusCode === 401) {
          // token过期或无效，清除登录信息并跳转登录页
          clearLoginInfo()
          app.globalData.token = ''
          app.globalData.userInfo = null
          wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
          setTimeout(() => {
            wx.navigateTo({ url: '/pages/login/index' })
          }, 1500)
          reject({ code: 401, message: '未授权' })
        } else {
          wx.showToast({ title: '服务器错误', icon: 'none' })
          reject({ code: res.statusCode, message: '服务器错误' })
        }
      },
      fail(err) {
        if (showLoading) wx.hideLoading()
        wx.showToast({ title: '网络异常，请检查网络', icon: 'none' })
        reject(err)
      }
    })
  })
}

/** GET请求 */
function get(url, data = {}, showLoading = true) {
  return request(url, 'GET', data, showLoading)
}

/** POST请求 */
function post(url, data = {}, showLoading = true) {
  return request(url, 'POST', data, showLoading)
}

/** PUT请求 */
function put(url, data = {}, showLoading = true) {
  return request(url, 'PUT', data, showLoading)
}

/** DELETE请求 */
function del(url, data = {}, showLoading = true) {
  return request(url, 'DELETE', data, showLoading)
}

function imageUrl(path) {
  if (!path) return ''
  if (path.indexOf('http') === 0) return path
  const base = app.globalData.baseUrl.replace(/\/api$/, '')
  return base + path
}

module.exports = { request, get, post, put, del, imageUrl }
