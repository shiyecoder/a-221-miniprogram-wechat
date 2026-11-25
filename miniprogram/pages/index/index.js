// pages/index/index.js - 首页
const { get } = require('../../utils/request')

Page({
  data: {
    // 搜索关键词
    keyword: '',
    // 轮播图数据（从后端动态加载）
    banners: [],
    // 分类列表（从后端动态加载）
    categories: [],
    // 热门菜品
    hotFoods: [],
    // 商家列表
    merchants: [],
    // 公告列表
    notices: [],
    // 是否正在刷新
    refreshing: false
  },

  onLoad() {
    this.loadData()
  },

  onShow() {},

  // 下拉刷新
  onPullDownRefresh() {
    this.setData({ refreshing: true })
    this.loadData().then(() => {
      this.setData({ refreshing: false })
      wx.stopPullDownRefresh()
    })
  },

  // 加载所有数据
  async loadData() {
    await Promise.all([
      this.loadBanners(),
      this.loadCategories(),
      this.loadHotFoods(),
      this.loadMerchants(),
      this.loadNotices()
    ])
  },

  // 加载轮播图
  async loadBanners() {
    try {
      const res = await get('/banner/wx/list', {}, false)
      this.setData({ banners: res.data || [] })
    } catch (e) {
      console.log('加载轮播图失败', e)
    }
  },

  // 加载分类导航
  async loadCategories() {
    const iconMap = {
      '招牌菜': '⭐', '米饭套餐': '🍚', '面食': '🍜', '饮品': '🧋',
      '小食': '🍟', '盖浇饭': '🍛', '炒菜': '🥘', '汤粥': '🍲',
      '川菜': '🌶️', '湘菜': '🔥', '凉菜': '🥗', '主食': '🍱',
      '西式简餐': '🍔', '中式套餐': '🥡', '沙拉轻食': '🥙', '饮品甜点': '🍰'
    }
    try {
      const res = await get('/food-category/wx/names', {}, false)
      const names = res.data || []
      const categories = names.map((name, index) => ({
        id: index + 1,
        name,
        icon: iconMap[name] || '🍽️'
      }))
      this.setData({ categories })
    } catch (e) {
      console.log('加载分类失败', e)
    }
  },

  // 加载热门菜品
  async loadHotFoods() {
    try {
      const res = await get('/food/wx/hot', {}, false)
      this.setData({ hotFoods: res.data || [] })
    } catch (e) {
      console.log('加载热门菜品失败', e)
    }
  },

  // 加载商家列表
  async loadMerchants() {
    try {
      const res = await get('/merchant/wx/list', {}, false)
      this.setData({ merchants: res.data || [] })
    } catch (e) {
      console.log('加载商家列表失败', e)
    }
  },

  // 加载公告
  async loadNotices() {
    try {
      const res = await get('/notice/wx/list', {}, false)
      this.setData({ notices: res.data || [] })
    } catch (e) {
      console.log('加载公告失败', e)
    }
  },

  // 搜索输入
  onSearchInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  // 执行搜索 — 跳转到搜索结果页
  onSearch() {
    const keyword = this.data.keyword.trim()
    if (!keyword) {
      wx.showToast({ title: '请输入搜索内容', icon: 'none' })
      return
    }
    wx.navigateTo({ url: '/pages/search/index?keyword=' + encodeURIComponent(keyword) })
  },

  // 跳转商家详情
  goMerchant(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/merchant/index?id=' + id })
  },

  // 跳转菜品详情
  goFoodDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/food-detail/index?id=' + id })
  },

  // 轮播图点击
  onBannerTap(e) {
    const item = e.currentTarget.dataset.item
    if (item.linkType === 1 && item.linkId) {
      wx.navigateTo({ url: '/pages/merchant/index?id=' + item.linkId })
    } else if (item.linkType === 2 && item.linkId) {
      wx.navigateTo({ url: '/pages/food-detail/index?id=' + item.linkId })
    }
  },

  // 分类点击 — 跳转到搜索页，用分类名作为关键词
  onCategoryTap(e) {
    const category = e.currentTarget.dataset.item
    wx.navigateTo({ url: '/pages/search/index?keyword=' + encodeURIComponent(category.name) })
  }
})
