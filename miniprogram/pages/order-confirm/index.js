const { get, post } = require('../../utils/request')
const { formatPrice } = require('../../utils/util')

Page({
  data: {
    merchantId: '',
    address: null,
    cartItems: [],
    coupons: [],
    usableCoupons: [],
    availableCoupons: [],
    allMyCoupons: [],
    selectedCoupon: null,
    showCouponPicker: false,
    couponTab: 0,
    remark: '',
    foodTotal: '0.00',
    deliveryFee: '0.00',
    couponDiscount: '0.00',
    totalPrice: '0.00',
    balance: '0.00',
    showPasswordPopup: false,
    payPassword: ''
  },

  onLoad(options) {
    if (options.merchantId) {
      this.setData({ merchantId: options.merchantId })
    }
  },

  onShow() {
    this.loadDefaultAddress()
    this.loadCartItems()
    this.loadMyCoupons()
    this.loadBalance()
  },

  async loadBalance() {
    try {
      const res = await get('/wx-user/wx/info', {}, false)
      this.setData({ balance: res.data?.balance || '0.00' })
    } catch (e) { console.log(e) }
  },

  async loadDefaultAddress() {
    try {
      const res = await get('/address/wx/list', {}, false)
      const addresses = res.data || []
      const defaultAddr = addresses.find(a => a.isDefault) || addresses[0] || null
      this.setData({ address: defaultAddr })
    } catch (e) { console.log('加载地址失败', e) }
  },

  async loadCartItems() {
    try {
      const res = await get('/cart/wx/list', {}, false)
      const allItems = res.data || []
      const cartItems = this.data.merchantId
        ? allItems.filter(item => String(item.merchantId) === String(this.data.merchantId))
        : allItems
      this.setData({ cartItems })
      this.calcPrice()
    } catch (e) { console.log('加载购物车失败', e) }
  },

  async loadMyCoupons() {
    try {
      const res = await get('/coupon/wx/my', { status: 0 }, false)
      this.setData({ coupons: res.data || [] })
    } catch (e) { console.log('加载优惠券失败', e) }
  },

  getUsableCoupons() {
    let foodTotal = 0
    this.data.cartItems.forEach(item => {
      foodTotal += (item.foodPrice || item.price || 0) * (item.quantity || 0)
    })
    return this.data.coupons.filter(c => foodTotal >= (c.threshold || 0))
  },

  calcPrice() {
    let foodTotal = 0
    this.data.cartItems.forEach(item => {
      foodTotal += (item.foodPrice || item.price || 0) * (item.quantity || 0)
    })
    const deliveryFee = 0
    let couponDiscount = 0
    if (this.data.selectedCoupon) {
      couponDiscount = this.data.selectedCoupon.discount || 0
    }
    const total = Math.max(0, foodTotal + deliveryFee - couponDiscount)
    this.setData({
      foodTotal: formatPrice(foodTotal),
      deliveryFee: formatPrice(deliveryFee),
      couponDiscount: formatPrice(couponDiscount),
      totalPrice: formatPrice(total)
    })
  },

  goSelectAddress() {
    wx.navigateTo({ url: '/pages/address/list/index?select=1' })
  },

  toggleCouponPicker() {
    if (!this.data.showCouponPicker) {
      this.setData({ usableCoupons: this.getUsableCoupons(), couponTab: 0 })
      this.loadAvailableCoupons()
      this.loadAllMyCoupons()
    }
    this.setData({ showCouponPicker: !this.data.showCouponPicker })
  },

  switchCouponTab(e) {
    this.setData({ couponTab: Number(e.currentTarget.dataset.index) })
  },

  async loadAvailableCoupons() {
    try {
      const res = await get('/coupon/wx/list', {}, false)
      this.setData({ availableCoupons: res.data || [] })
    } catch (e) { console.log('加载可领取优惠券失败', e) }
  },

  async loadAllMyCoupons() {
    try {
      const res = await get('/coupon/wx/my', {}, false)
      this.setData({ allMyCoupons: res.data || [] })
    } catch (e) { console.log('加载我的优惠券失败', e) }
  },

  async receiveCoupon(e) {
    const couponId = e.currentTarget.dataset.id
    try {
      await post('/coupon/wx/receive', { couponId })
      wx.showToast({ title: '领取成功', icon: 'success' })
      await Promise.all([
        this.loadAvailableCoupons(),
        this.loadMyCoupons(),
        this.loadAllMyCoupons()
      ])
      this.setData({ usableCoupons: this.getUsableCoupons() })
    } catch (e) { console.log('领取失败', e) }
  },

  selectCoupon(e) {
    const index = e.currentTarget.dataset.index
    const coupon = this.data.usableCoupons[index]
    this.setData({ selectedCoupon: coupon, showCouponPicker: false })
    this.calcPrice()
  },

  clearCoupon() {
    this.setData({ selectedCoupon: null, showCouponPicker: false })
    this.calcPrice()
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value })
  },

  submitOrder() {
    if (!this.data.address) {
      wx.showToast({ title: '请选择收货地址', icon: 'none' })
      return
    }
    if (this.data.cartItems.length === 0) {
      wx.showToast({ title: '购物车为空', icon: 'none' })
      return
    }
    const total = parseFloat(this.data.totalPrice)
    const balance = parseFloat(this.data.balance)
    if (balance < total) {
      wx.showModal({
        title: '余额不足',
        content: '当前余额 ¥' + balance.toFixed(2) + '，需支付 ¥' + total.toFixed(2) + '，请先充值',
        confirmText: '去充值',
        success: (res) => {
          if (res.confirm) wx.navigateTo({ url: '/pages/recharge/index' })
        }
      })
      return
    }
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
      const params = {
        merchantId: this.data.merchantId,
        addressId: this.data.address.id,
        remark: this.data.remark,
        payPassword: payPassword
      }
      if (this.data.selectedCoupon) {
        params.userCouponId = this.data.selectedCoupon.id
      }
      const res = await post('/order/wx/create', params)
      this.setData({ showPasswordPopup: false })
      wx.showToast({ title: '支付成功', icon: 'success' })
      setTimeout(() => {
        const orderId = res.data && (res.data.id || res.data.orderId)
        if (orderId) {
          wx.redirectTo({ url: '/pages/order-detail/index?id=' + orderId })
        } else {
          wx.switchTab({ url: '/pages/order-list/index' })
        }
      }, 1000)
    } catch (e) {
      console.log('下单失败', e)
    }
  }
})
