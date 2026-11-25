// pages/cart/index.js - 购物车页
const { get, put, del } = require('../../utils/request')
const { formatPrice } = require('../../utils/util')

const app = getApp()

Page({
  data: {
    // 按商家分组的购物车列表
    cartGroups: [],
    // 总价
    totalPrice: '0.00',
    // 总数量
    totalCount: 0,
    // 是否为空
    isEmpty: true,
    // 全选状态
    allSelected: true
  },

  onShow() {
    this.loadCartList()
  },

  // 加载购物车列表
  async loadCartList() {
    if (!app.globalData.token) {
      this.setData({ isEmpty: true, cartGroups: [], totalPrice: '0.00', totalCount: 0 })
      return
    }
    try {
      const res = await get('/cart/wx/list', {}, false)
      const items = res.data || []
      if (items.length === 0) {
        this.setData({ isEmpty: true, cartGroups: [], totalPrice: '0.00', totalCount: 0 })
        return
      }

      // 按商家分组
      const groupMap = {}
      items.forEach(item => {
        item.selected = true
        const mid = item.merchantId
        if (!groupMap[mid]) {
          groupMap[mid] = {
            merchantId: mid,
            merchantName: item.merchantName || '商家',
            items: []
          }
        }
        groupMap[mid].items.push(item)
      })

      const cartGroups = Object.values(groupMap)
      this.setData({ cartGroups, isEmpty: false })
      this.calcTotal()
    } catch (e) {
      console.log('加载购物车失败', e)
      this.setData({ isEmpty: true })
    }
  },

  // 计算总价
  calcTotal() {
    let totalPrice = 0
    let totalCount = 0
    let allSelected = true
    this.data.cartGroups.forEach(group => {
      group.items.forEach(item => {
        if (item.selected) {
          totalPrice += (item.foodPrice || item.price || 0) * (item.quantity || 0)
          totalCount += item.quantity || 0
        } else {
          allSelected = false
        }
      })
    })
    this.setData({
      totalPrice: formatPrice(totalPrice),
      totalCount,
      allSelected
    })
  },

  // 选择/取消选择商品
  toggleSelect(e) {
    const { groupIndex, itemIndex } = e.currentTarget.dataset
    const key = `cartGroups[${groupIndex}].items[${itemIndex}].selected`
    this.setData({
      [key]: !this.data.cartGroups[groupIndex].items[itemIndex].selected
    })
    this.calcTotal()
  },

  // 全选/取消全选
  toggleAll() {
    const allSelected = !this.data.allSelected
    const cartGroups = this.data.cartGroups.map(group => ({
      ...group,
      items: group.items.map(item => ({ ...item, selected: allSelected }))
    }))
    this.setData({ cartGroups, allSelected })
    this.calcTotal()
  },

  // 增加数量
  async addQuantity(e) {
    const { groupIndex, itemIndex } = e.currentTarget.dataset
    const item = this.data.cartGroups[groupIndex].items[itemIndex]
    const newQty = item.quantity + 1
    try {
      await put('/cart/wx/update', { id: item.id, quantity: newQty }, false)
      const key = `cartGroups[${groupIndex}].items[${itemIndex}].quantity`
      this.setData({ [key]: newQty })
      this.calcTotal()
    } catch (e) {
      console.log('更新数量失败', e)
    }
  },

  // 减少数量
  async minusQuantity(e) {
    const { groupIndex, itemIndex } = e.currentTarget.dataset
    const item = this.data.cartGroups[groupIndex].items[itemIndex]
    if (item.quantity <= 1) {
      this.deleteItem(e)
      return
    }
    const newQty = item.quantity - 1
    try {
      await put('/cart/wx/update', { id: item.id, quantity: newQty }, false)
      const key = `cartGroups[${groupIndex}].items[${itemIndex}].quantity`
      this.setData({ [key]: newQty })
      this.calcTotal()
    } catch (e) {
      console.log('更新数量失败', e)
    }
  },

  // 删除商品
  deleteItem(e) {
    const { groupIndex, itemIndex } = e.currentTarget.dataset
    const item = this.data.cartGroups[groupIndex].items[itemIndex]
    wx.showModal({
      title: '提示',
      content: '确定要删除该商品吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await del('/cart/wx/' + item.id, {}, false)
            this.loadCartList()
          } catch (e) {
            console.log('删除失败', e)
          }
        }
      }
    })
  },

  // 去结算
  goCheckout() {
    if (this.data.totalCount === 0) {
      wx.showToast({ title: '请选择商品', icon: 'none' })
      return
    }
    // 获取第一个有选中商品的商家
    const selectedGroup = this.data.cartGroups.find(g => g.items.some(i => i.selected))
    if (selectedGroup) {
      wx.navigateTo({
        url: '/pages/order-confirm/index?merchantId=' + selectedGroup.merchantId
      })
    }
  },

  // 去首页逛逛
  goHome() {
    wx.switchTab({ url: '/pages/index/index' })
  }
})
