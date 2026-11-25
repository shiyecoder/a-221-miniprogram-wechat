// pages/login/index.js - 登录页
const { post } = require('../../utils/request')
const { setToken, setUserInfo } = require('../../utils/auth')

const app = getApp()

Page({
  data: {
    phone: '',
    password: '',
    showPassword: false
  },

  // 手机号输入
  onPhoneInput(e) {
    this.setData({ phone: e.detail.value })
  },

  // 密码输入
  onPasswordInput(e) {
    this.setData({ password: e.detail.value })
  },

  // 切换密码可见
  togglePassword() {
    this.setData({ showPassword: !this.data.showPassword })
  },

  // 登录
  async onLogin() {
    const { phone } = this.data
    if (!phone) {
      wx.showToast({ title: '请输入手机号', icon: 'none' })
      return
    }
    if (!/^1\d{10}$/.test(phone)) {
      wx.showToast({ title: '手机号格式不正确', icon: 'none' })
      return
    }

    try {
      const res = await post('/auth/wx/login', { phone })
      const { token, userInfo } = res.data || res

      // 保存登录信息
      if (token) {
        setToken(token)
        app.globalData.token = token
      }
      if (userInfo) {
        setUserInfo(userInfo)
        app.globalData.userInfo = userInfo
      }

      wx.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => {
        wx.switchTab({ url: '/pages/index/index' })
      }, 1000)
    } catch (e) {
      console.log('登录失败', e)
    }
  }
})
