// pages/merchant/index.js - 商家详情页
const { get, post } = require('../../utils/request')
const { formatPrice } = require('../../utils/util')

const app = getApp()

Page({
  data: {
    merchantId: '',
    merchant: {},
    categories: [],
    foods: [],
    currentCategoryIndex: 0,
    // 购物车相关
    cartItems: [],
    cartTotal: 0,
    cartCount: 0,
    showCartDetail: false
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ merchantId: options.id })
      this.loadMerchantDetail()
      this.loadCategories()
      this.loadCartItems()
    }
  },

  // 加载商家信息
  async loadMerchantDetail() {
    try {
      const res = await get('/merchant/wx/' + this.data.merchantId)
      this.setData({ merchant: res.data || {} })
      wx.setNavigationBarTitle({ title: res.data.name || '商家详情' })
    } catch (e) {
      console.log('加载商家信息失败', e)
    }
  },

  // 加载分类列表
  async loadCategories() {
    try {
      const res = await get('/food-category/wx/merchant/' + this.data.merchantId)
      const categories = res.data || []
      this.setData({ categories })
      if (categories.length > 0) {
        this.loadFoods(categories[0].id)
      }
    } catch (e) {
      console.log('加载分类失败', e)
    }
  },

  // 加载菜品列表
  async loadFoods(categoryId) {
    try {
      const params = { merchantId: this.data.merchantId }
      if (categoryId) params.categoryId = categoryId
      const res = await get('/food/wx/list', params, false)
      this.setData({ foods: res.data || [] })
    } catch (e) {
      console.log('加载菜品失败', e)
    }
  },

  // 加载购物车
  async loadCartItems() {
    try {
      const res = await get('/cart/wx/list', {}, false)
      const allItems = res.data || []
      // 筛选当前商家的购物车商品
      const cartItems = allItems.filter(item => String(item.merchantId) === String(this.data.merchantId))
      this.calcCart(cartItems)
    } catch (e) {
      console.log('加载购物车失败', e)
    }
  },

  // 计算购物车总价和数量
  calcCart(cartItems) {
    let cartTotal = 0
    let cartCount = 0
    cartItems.forEach(item => {
      cartTotal += (item.foodPrice || item.price || 0) * (item.quantity || 0)
      cartCount += item.quantity || 0
    })
    this.setData({
      cartItems,
      cartTotal: formatPrice(cartTotal),
      cartCount
    })
  },

  // 切换分类
  onCategoryTap(e) {
    const index = e.currentTarget.dataset.index
    const category = this.data.categories[index]
    this.setData({ currentCategoryIndex: index })
    if (category) {
      this.loadFoods(category.id)
    }
  },

  // 跳转菜品详情
  goFoodDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/food-detail/index?id=' + id })
  },

  // 添加到购物车
  async addToCart(e) {
    if (!app.checkLogin()) return
    const food = e.currentTarget.dataset.food
    try {
      await post('/cart/wx/add', {
        merchantId: this.data.merchantId,
        foodId: food.id,
        quantity: 1
      })
      wx.showToast({ title: '已加入购物车', icon: 'success' })
      this.loadCartItems()
    } catch (e) {
      console.log('加入购物车失败', e)
    }
  },

  // 切换购物车详情显示
  toggleCartDetail() {
    if (this.data.cartCount === 0) return
    this.setData({ showCartDetail: !this.data.showCartDetail })
  },

  // 关闭购物车详情
  closeCartDetail() {
    this.setData({ showCartDetail: false })
  },

  // 去结算
  goCheckout() {
    if (this.data.cartCount === 0) {
      wx.showToast({ title: '购物车为空', icon: 'none' })
      return
    }
    wx.navigateTo({
      url: '/pages/order-confirm/index?merchantId=' + this.data.merchantId
    })
  }
})
