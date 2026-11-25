// pages/coupon/index.js - 优惠券页
const { get, post } = require('../../utils/request')

Page({
  data: {
    currentTab: 0,
    // 可领取的优惠券
    availableCoupons: [],
    // 我的优惠券
    myCoupons: []
  },

  onLoad() {
    this.loadAvailableCoupons()
    this.loadMyCoupons()
  },

  // 切换Tab
  switchTab(e) {
    const index = e.currentTarget.dataset.index
    this.setData({ currentTab: index })
  },

  // 加载可领取优惠券
  async loadAvailableCoupons() {
    try {
      const res = await get('/coupon/wx/list', {}, false)
      this.setData({ availableCoupons: res.data || [] })
    } catch (e) {
      console.log('加载优惠券失败', e)
    }
  },

  // 加载我的优惠券
  async loadMyCoupons() {
    try {
      const res = await get('/coupon/wx/my', {}, false)
      this.setData({ myCoupons: res.data || [] })
    } catch (e) {
      console.log('加载我的优惠券失败', e)
    }
  },

  // 领取优惠券
  async receiveCoupon(e) {
    const couponId = e.currentTarget.dataset.id
    try {
      await post('/coupon/wx/receive', { couponId })
      wx.showToast({ title: '领取成功', icon: 'success' })
      this.loadAvailableCoupons()
      this.loadMyCoupons()
    } catch (e) {
      console.log('领取失败', e)
    }
  }
})
