// pages/food-detail/index.js - 菜品详情页
const { get, post, imageUrl } = require('../../utils/request')

const app = getApp()

Page({
  data: {
    foodId: '',
    food: {},
    reviews: []
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ foodId: options.id })
      this.loadFoodDetail()
    }
  },

  // 加载菜品详情
  async loadFoodDetail() {
    try {
      const res = await get('/food/wx/' + this.data.foodId)
      const food = res.data || {}
      this.setData({ food })
      wx.setNavigationBarTitle({ title: food.name || '菜品详情' })
      if (food.merchantId) {
        this.loadReviews(food.merchantId)
      }
    } catch (e) {
      console.log('加载菜品详情失败', e)
    }
  },

  // 加载商家评价
  async loadReviews(merchantId) {
    try {
      const res = await get('/review/wx/food/' + merchantId, {}, false)
      this.setData({ reviews: res.data || [] })
    } catch (e) {
      console.log('加载评价失败', e)
    }
  },

  // 加入购物车
  async addToCart() {
    if (!app.checkLogin()) return
    const { food } = this.data
    try {
      await post('/cart/wx/add', {
        merchantId: food.merchantId,
        foodId: food.id,
        quantity: 1
      })
      wx.showToast({ title: '已加入购物车', icon: 'success' })
    } catch (e) {
      console.log('加入购物车失败', e)
    }
  },

  // 预览图片
  previewImage() {
    if (this.data.food.image) {
      const url = imageUrl(this.data.food.image)
      wx.previewImage({
        urls: [url],
        current: url
      })
    }
  }
})
