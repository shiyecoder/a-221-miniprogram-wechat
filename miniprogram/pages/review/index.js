// pages/review/index.js - 评价页（支持提交和查看模式）
const { get, post } = require('../../utils/request')

Page({
  data: {
    orderId: '',
    merchantId: '',
    mode: 'write', // 'write' | 'view'
    rating: 5,
    content: '',
    stars: [1, 2, 3, 4, 5],
    review: null,
    loading: false
  },

  onLoad(options) {
    if (options.orderId) this.setData({ orderId: options.orderId })
    if (options.merchantId) this.setData({ merchantId: options.merchantId })

    if (options.mode === 'view') {
      wx.setNavigationBarTitle({ title: '查看评价' })
      this.setData({ mode: 'view' })
      this.loadReview()
    } else {
      wx.setNavigationBarTitle({ title: '提交评价' })
    }
  },

  async loadReview() {
    this.setData({ loading: true })
    try {
      const res = await get('/review/wx/order/' + this.data.orderId)
      const review = res.data
      if (review) {
        this.setData({
          review,
          rating: review.rating,
          content: review.content
        })
      } else {
        wx.showToast({ title: '未找到评价', icon: 'none' })
      }
    } catch (e) {
      console.log('加载评价失败', e)
    }
    this.setData({ loading: false })
  },

  onStarTap(e) {
    if (this.data.mode === 'view') return
    const star = e.currentTarget.dataset.star
    this.setData({ rating: star })
  },

  onContentInput(e) {
    this.setData({ content: e.detail.value })
  },

  async submitReview() {
    const { orderId, merchantId, rating, content } = this.data

    if (!content.trim()) {
      wx.showToast({ title: '请输入评价内容', icon: 'none' })
      return
    }

    try {
      await post('/review/wx/save', {
        orderId,
        merchantId,
        rating,
        content: content.trim()
      })
      wx.showToast({ title: '评价成功', icon: 'success' })
      setTimeout(() => {
        wx.navigateBack()
      }, 1000)
    } catch (e) {
      console.log('评价失败', e)
    }
  }
})
