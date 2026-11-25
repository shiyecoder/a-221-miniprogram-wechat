const { get, post } = require('../../utils/request')

Page({
  data: {
    balance: '0.00',
    amountOptions: [10, 20, 50, 100, 200, 500],
    selectedAmount: null,
    customAmount: '',
    showPasswordPopup: false,
    payPassword: '',
    records: []
  },

  onShow() {
    this.loadBalance()
    this.loadRecords()
  },

  async loadBalance() {
    try {
      const res = await get('/wx-user/wx/info', {}, false)
      this.setData({ balance: res.data?.balance || '0.00' })
    } catch (e) { console.log(e) }
  },

  async loadRecords() {
    try {
      const res = await get('/wx-user/wx/balance-records', {}, false)
      this.setData({ records: res.data || [] })
    } catch (e) { console.log(e) }
  },

  selectAmount(e) {
    const amount = e.currentTarget.dataset.amount
    this.setData({ selectedAmount: amount, customAmount: '' })
  },

  onCustomInput(e) {
    this.setData({ customAmount: e.detail.value, selectedAmount: null })
  },

  getRechargeAmount() {
    if (this.data.selectedAmount) return this.data.selectedAmount
    const custom = parseFloat(this.data.customAmount)
    if (custom > 0) return custom
    return 0
  },

  onRecharge() {
    const amount = this.getRechargeAmount()
    if (amount <= 0) {
      wx.showToast({ title: '请选择或输入充值金额', icon: 'none' })
      return
    }
    this.setData({ showPasswordPopup: true, payPassword: '' })
  },

  onPasswordInput(e) {
    this.setData({ payPassword: e.detail.value })
  },

  closePasswordPopup() {
    this.setData({ showPasswordPopup: false, payPassword: '' })
  },

  async confirmRecharge() {
    const amount = this.getRechargeAmount()
    const { payPassword } = this.data
    if (!payPassword || payPassword.length !== 6) {
      wx.showToast({ title: '请输入6位支付密码', icon: 'none' })
      return
    }
    try {
      const res = await post('/wx-user/wx/recharge', { amount, payPassword })
      wx.showToast({ title: '充值成功', icon: 'success' })
      this.setData({ showPasswordPopup: false, payPassword: '', selectedAmount: null, customAmount: '' })
      this.loadBalance()
      this.loadRecords()
    } catch (e) {
      console.log('充值失败', e)
    }
  }
})
