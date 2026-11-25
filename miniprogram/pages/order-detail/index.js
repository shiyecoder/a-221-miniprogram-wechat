const { get, put } = require('../../utils/request')
const { formatTime, formatPrice } = require('../../utils/util')

Page({
  data: {
    orderId: '',
    order: {},
    statusText: '',
    statusIcon: '',
    showPasswordPopup: false,
    payPassword: ''
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ orderId: options.id })
      this.loadOrderDetail()
    }
  },

  async loadOrderDetail() {
    try {
      const res = await get('/order/wx/' + this.data.orderId)
      const order = res.data || {}
      order.createTimeText = formatTime(order.createTime)
      order.payTimeText = order.payTime ? formatTime(order.payTime) : ''

      const statusMap = {
        0: { text: '待支付', icon: '💰' },
        1: { text: '待接单', icon: '⏳' },
        2: { text: '制作中', icon: '👨‍🍳' },
        3: { text: '配送中', icon: '🚗' },
        4: { text: '已完成', icon: '✅' },
        5: { text: '已取消', icon: '❌' }
      }
      const statusInfo = statusMap[order.status] || { text: '未知', icon: '❓' }

      this.setData({ order, statusText: statusInfo.text, statusIcon: statusInfo.icon })
    } catch (e) {
      console.log('加载订单详情失败', e)
    }
  },

  payOrder() {
    this.setData({ showPasswordPopup: true, payPassword: '' })
  },

  onPayPasswordInput(e) {
    this.setData({ payPassword: e.detail.value })
  },

  closePasswordPopup() {
    this.setData({ showPasswordPopup: false, payPassword: '' })
  },

  async confirmPay() {
    const { payPassword } = this.data
    if (!payPassword || payPassword.length !== 6) {
      wx.showToast({ title: '请输入6位支付密码', icon: 'none' })
      return
    }
    try {
      await put('/order/wx/pay', { id: this.data.orderId, payPassword })
      this.setData({ showPasswordPopup: false })
      wx.showToast({ title: '支付成功', icon: 'success' })
      this.loadOrderDetail()
    } catch (e) {
      console.log('支付失败', e)
    }
  },

  cancelOrder() {
    wx.showModal({
      title: '取消订单',
      content: '确定要取消该订单吗？已支付金额将退回账户余额',
      success: async (res) => {
        if (res.confirm) {
          try {
            await put('/order/wx/cancel', { id: this.data.orderId, cancelReason: '用户取消' })
            wx.showToast({ title: '已取消，余额已退回', icon: 'success' })
            this.loadOrderDetail()
          } catch (e) {
            console.log('取消失败', e)
          }
        }
      }
    })
  },

  reorder() {
    wx.navigateTo({ url: '/pages/merchant/index?id=' + this.data.order.merchantId })
  },

  goReview() {
    wx.navigateTo({
      url: '/pages/review/index?orderId=' + this.data.orderId + '&merchantId=' + this.data.order.merchantId
    })
  },

  viewReview() {
    wx.navigateTo({
      url: '/pages/review/index?orderId=' + this.data.orderId + '&mode=view'
    })
  },

  copyOrderNo() {
    wx.setClipboardData({
      data: this.data.order.orderNo || String(this.data.orderId),
      success() { wx.showToast({ title: '已复制', icon: 'success' }) }
    })
  }
})
