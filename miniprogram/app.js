// app.js - 小程序入口文件
const { getToken, getUserInfo } = require('./utils/auth')

App({
  globalData: {
    baseUrl: 'http://localhost:8082/api',
    token: '',
    userInfo: null
  },

  onLaunch() {
    // 检查登录状态
    const token = getToken()
    const userInfo = getUserInfo()
    if (token) {
      this.globalData.token = token
      this.globalData.userInfo = userInfo
    }
  },

  /**
   * 检查是否已登录，未登录则跳转登录页
   * @returns {boolean} 是否已登录
   */
  checkLogin() {
    if (!this.globalData.token) {
      wx.navigateTo({ url: '/pages/login/index' })
      return false
    }
    return true
  }
})
