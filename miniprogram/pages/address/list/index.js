// pages/address/list/index.js - 地址列表页
const { get, put, del } = require('../../../utils/request')

Page({
  data: {
    addresses: [],
    isEmpty: false,
    isSelect: false  // 是否为选择模式
  },

  onLoad(options) {
    if (options.select === '1') {
      this.setData({ isSelect: true })
    }
  },

  onShow() {
    this.loadAddresses()
  },

  // 加载地址列表
  async loadAddresses() {
    try {
      const res = await get('/address/wx/list')
      const addresses = res.data || []
      this.setData({
        addresses,
        isEmpty: addresses.length === 0
      })
    } catch (e) {
      console.log('加载地址失败', e)
      this.setData({ isEmpty: true })
    }
  },

  // 选择地址（选择模式下）
  selectAddress(e) {
    if (!this.data.isSelect) return
    const address = e.currentTarget.dataset.item
    // 将选中的地址存到全局或通过事件传递
    const pages = getCurrentPages()
    const prevPage = pages[pages.length - 2]
    if (prevPage) {
      prevPage.setData({ address: address })
    }
    wx.navigateBack()
  },

  // 设置默认地址
  async setDefault(e) {
    const id = e.currentTarget.dataset.id
    try {
      await put('/address/wx/default/' + id)
      wx.showToast({ title: '已设为默认', icon: 'success' })
      this.loadAddresses()
    } catch (e) {
      console.log('设置默认失败', e)
    }
  },

  // 编辑地址
  editAddress(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/address/edit/index?id=' + id })
  },

  // 删除地址
  deleteAddress(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '提示',
      content: '确定要删除该地址吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await del('/address/wx/' + id)
            wx.showToast({ title: '已删除', icon: 'success' })
            this.loadAddresses()
          } catch (e) {
            console.log('删除失败', e)
          }
        }
      }
    })
  },

  // 新增地址
  addAddress() {
    wx.navigateTo({ url: '/pages/address/edit/index' })
  }
})
