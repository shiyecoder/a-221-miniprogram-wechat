const { post } = require('../../utils/request')

Page({
  data: {
    password: '',
    confirmPassword: ''
  },

  onPasswordInput(e) {
    this.setData({ password: e.detail.value })
  },

  onConfirmInput(e) {
    this.setData({ confirmPassword: e.detail.value })
  },

  async onSubmit() {
    const { password, confirmPassword } = this.data
    if (!password || password.length !== 6) {
      wx.showToast({ title: '请输入6位数字密码', icon: 'none' })
      return
    }
    if (password !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' })
      return
    }
    try {
      await post('/wx-user/wx/pay-password', { payPassword: password })
      wx.showToast({ title: '设置成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 1000)
    } catch (e) {
      console.log('设置支付密码失败', e)
    }
  }
})
