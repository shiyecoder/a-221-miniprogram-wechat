// auth.js - 登录态管理

const TOKEN_KEY = 'auth_token'
const USER_KEY = 'user_info'

/** 保存token */
function setToken(token) {
  wx.setStorageSync(TOKEN_KEY, token)
}

/** 获取token */
function getToken() {
  return wx.getStorageSync(TOKEN_KEY) || ''
}

/** 保存用户信息 */
function setUserInfo(userInfo) {
  wx.setStorageSync(USER_KEY, JSON.stringify(userInfo))
}

/** 获取用户信息 */
function getUserInfo() {
  const data = wx.getStorageSync(USER_KEY)
  if (data) {
    try {
      return JSON.parse(data)
    } catch (e) {
      return null
    }
  }
  return null
}

/** 清除登录信息 */
function clearLoginInfo() {
  wx.removeStorageSync(TOKEN_KEY)
  wx.removeStorageSync(USER_KEY)
}

/** 判断是否已登录 */
function isLoggedIn() {
  return !!getToken()
}

module.exports = {
  setToken,
  getToken,
  setUserInfo,
  getUserInfo,
  clearLoginInfo,
  isLoggedIn
}
