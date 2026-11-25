// pages/order-list/index.js - 订单列表页
const { get, put } = require('../../utils/request')
const { formatTime } = require('../../utils/util')

const app = getApp()

Page({
  data: {
    // 状态选项卡
    tabs: [
      { key: '', name: '全部' },
      { key: '0', name: '待支付' },
      { key: '1', name: '待接单' },
      { key: '2', name: '制作中' },
      { key: '3', name: '配送中' },
      { key: '4', name: '已完成' }
    ],
    currentTab: 0,
    currentStatus: '',
    orders: [],
    isEmpty: false
  },

  onLoad(options) {
    if (options.status) {
      const tabIndex = this.data.tabs.findIndex(t => t.key === options.status)
      if (tabIndex >= 0) {
        this.setData({ currentTab: tabIndex, currentStatus: options.status })
      }
    }
  },

  onShow() {
    const filterStatus = app.globalData.orderFilterStatus
    if (filterStatus !== undefined && filterStatus !== null) {
      const tabIndex = this.data.tabs.findIndex(t => t.key === String(filterStatus))
      if (tabIndex >= 0) {
        this.setData({ currentTab: tabIndex, currentStatus: this.data.tabs[tabIndex].key })
      }
      app.globalData.orderFilterStatus = null
    }
    this.loadOrders()
  },

  // 切换状态tab
  switchTab(e) {
    const index = e.currentTarget.dataset.index
    const tab = this.data.tabs[index]
    this.setData({
      currentTab: index,
      currentStatus: tab.key,
      orders: []
    })
    this.loadOrders()
  },

  // 加载订单列表
  async loadOrders() {
    if (!app.globalData.token) {
      this.setData({ orders: [], isEmpty: true })
      return
    }
    try {
      const params = {}
      if (this.data.currentStatus !== '') {
        params.status = this.data.currentStatus
      }
      const res = await get('/order/wx/list', params)
      const orders = (res.data || []).map(order => ({
        ...order,
        createTimeText: formatTime(order.createTime),
        statusText: this.getStatusText(order.status)
      }))
      this.setData({
        orders,
        isEmpty: orders.length === 0
      })
    } catch (e) {
      console.log('加载订单失败', e)
      this.setData({ isEmpty: true })
    }
  },

  // 获取状态文字
  getStatusText(status) {
    const map = {
      0: '待支付',
      1: '待接单',
      2: '制作中',
      3: '配送中',
      4: '已完成',
      5: '已取消'
    }
    return map[status] || '未知'
  },

  // 跳转订单详情
  goOrderDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/order-detail/index?id=' + id })
  },

  // 支付订单
  async payOrder(e) {
    const id = e.currentTarget.dataset.id
    try {
      // 后端接口参数名为id
      await put('/order/wx/pay', { id })
      wx.showToast({ title: '支付成功', icon: 'success' })
      this.loadOrders()
    } catch (e) {
      console.log('支付失败', e)
    }
  },

  // 取消订单
  cancelOrder(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '取消订单',
      content: '确定要取消该订单吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            // 后端接口参数名为id和cancelReason
            await put('/order/wx/cancel', { id, cancelReason: '用户取消' })
            wx.showToast({ title: '已取消', icon: 'success' })
            this.loadOrders()
          } catch (e) {
            console.log('取消失败', e)
          }
        }
      }
    })
  },

  // 再来一单（跳转到对应商家）
  reorder(e) {
    const merchantId = e.currentTarget.dataset.merchantid
    wx.navigateTo({ url: '/pages/merchant/index?id=' + merchantId })
  },

  // 去评价
  goReview(e) {
    const { id, merchantid } = e.currentTarget.dataset
    wx.navigateTo({
      url: '/pages/review/index?orderId=' + id + '&merchantId=' + merchantid
    })
  },

  // 查看评价
  viewReview(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: '/pages/review/index?orderId=' + id + '&mode=view'
    })
  }
})
