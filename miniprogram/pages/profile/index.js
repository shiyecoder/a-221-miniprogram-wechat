const { isLoggedIn, getUserInfo, clearLoginInfo } = require('../../utils/auth')
const { get } = require('../../utils/request')

const app = getApp()

Page({
  data: {
    isLogin: false,
    userInfo: null,
    balance: '0.00',
    menuList: [
      { id: 'orders', icon: '📋', title: '我的订单', url: '/pages/order-list/index' },
      { id: 'address', icon: '📍', title: '收货地址', url: '/pages/address/list/index' },
      { id: 'coupon', icon: '🎫', title: '优惠券', url: '/pages/coupon/index' },
      { id: 'reviews', icon: '⭐', title: '我的评价', url: '/pages/my-reviews/index' },
      { id: 'recharge', icon: '💳', title: '充值中心', url: '/pages/recharge/index' },
      { id: 'payPassword', icon: '🔐', title: '支付密码', url: '/pages/pay-password/index' },
      { id: 'about', icon: 'ℹ️', title: '关于我们', url: '' },
      { id: 'logout', icon: '🚪', title: '退出登录', url: '' }
    ],
    orderShortcuts: [
      { status: '0', icon: '💰', title: '待支付' },
      { status: '1', icon: '⏳', title: '待接单' },
      { status: '2', icon: '👨‍🍳', title: '制作中' },
      { status: '3', icon: '🚗', title: '配送中' },
      { status: '4', icon: '✅', title: '已完成' }
    ]
  },

  onShow() {
    const loginStatus = isLoggedIn()
    const userInfo = getUserInfo() || app.globalData.userInfo
    this.setData({ isLogin: loginStatus, userInfo: userInfo })
    if (loginStatus) {
      this.loadBalance()
    }
  },

  async loadBalance() {
    try {
      const res = await get('/wx-user/wx/info', {}, false)
      if (res.data) {
        this.setData({ balance: res.data.balance || '0.00' })
      }
    } catch (e) { console.log(e) }
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/index' })
  },

  goRecharge() {
    if (!this.data.isLogin) { this.goLogin(); return }
    wx.navigateTo({ url: '/pages/recharge/index' })
  },

  onMenuTap(e) {
    const item = e.currentTarget.dataset.item

    if (item.id === 'logout') {
      this.onLogout()
      return
    }

    if (item.id === 'about') {
      wx.showModal({
        title: '关于我们',
        content: '外卖点餐系统 v1.0.0\n为您提供便捷的点餐服务',
        showCancel: false
      })
      return
    }

    if (!this.data.isLogin && item.id !== 'about') {
      this.goLogin()
      return
    }

    if (item.url) {
      if (item.id === 'orders') {
        app.globalData.orderFilterStatus = ''
        wx.switchTab({ url: '/pages/order-list/index' })
      } else {
        wx.navigateTo({ url: item.url })
      }
    }
  },

  goOrderByStatus(e) {
    if (!this.data.isLogin) { this.goLogin(); return }
    const status = e.currentTarget.dataset.status
    app.globalData.orderFilterStatus = status
    wx.switchTab({ url: '/pages/order-list/index' })
  },

  onLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          clearLoginInfo()
          app.globalData.token = ''
          app.globalData.userInfo = null
          this.setData({ isLogin: false, userInfo: null, balance: '0.00' })
          wx.showToast({ title: '已退出登录', icon: 'success' })
        }
      }
    })
  }
})
