const { get } = require('../../utils/request')

Page({
  data: {
    keyword: '',
    foods: [],
    merchants: [],
    searched: false,
    loading: false
  },

  onLoad(options) {
    if (options.keyword) {
      this.setData({ keyword: decodeURIComponent(options.keyword) })
      this.doSearch()
    }
  },

  onInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  onSearch() {
    this.doSearch()
  },

  onClear() {
    this.setData({ keyword: '', foods: [], merchants: [], searched: false })
  },

  async doSearch() {
    const keyword = this.data.keyword.trim()
    if (!keyword) {
      wx.showToast({ title: '请输入搜索内容', icon: 'none' })
      return
    }
    this.setData({ loading: true, searched: true })
    try {
      const [foodRes, merchantRes] = await Promise.all([
        get('/food/wx/search', { keyword }, false),
        get('/merchant/wx/list', { name: keyword }, false)
      ])
      this.setData({
        foods: foodRes.data || [],
        merchants: merchantRes.data || []
      })
    } catch (e) {
      console.log('搜索失败', e)
    } finally {
      this.setData({ loading: false })
    }
  },

  goFoodDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/food-detail/index?id=' + id })
  },

  goMerchant(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/merchant/index?id=' + id })
  }
})
