const { get } = require('../../utils/request')
const { formatTime } = require('../../utils/util')

Page({
  data: {
    reviews: [],
    isEmpty: false,
    loading: true
  },

  onShow() {
    this.loadReviews()
  },

  async loadReviews() {
    this.setData({ loading: true })
    try {
      const res = await get('/review/wx/mine')
      const reviews = (res.data || []).map(r => ({
        ...r,
        createTimeText: formatTime(r.createTime),
        starsArr: [1, 2, 3, 4, 5]
      }))
      this.setData({
        reviews,
        isEmpty: reviews.length === 0,
        loading: false
      })
    } catch (e) {
      console.log('加载评价失败', e)
      this.setData({ isEmpty: true, loading: false })
    }
  },

  goOrderDetail(e) {
    const orderId = e.currentTarget.dataset.orderid
    if (orderId) {
      wx.navigateTo({ url: '/pages/order-detail/index?id=' + orderId })
    }
  }
})
