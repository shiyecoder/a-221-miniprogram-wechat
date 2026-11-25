// pages/address/edit/index.js - 地址编辑页
const { get, post, put } = require('../../../utils/request')

Page({
  data: {
    id: '',
    isEdit: false,
    name: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: false,
    // 地区选择
    region: ['', '', '']
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ id: options.id, isEdit: true })
      wx.setNavigationBarTitle({ title: '编辑地址' })
      this.loadAddress()
    } else {
      wx.setNavigationBarTitle({ title: '新增地址' })
    }
  },

  // 加载地址信息（编辑模式）
  async loadAddress() {
    try {
      const res = await get('/address/wx/list')
      const addresses = res.data || []
      const address = addresses.find(a => String(a.id) === String(this.data.id))
      if (address) {
        this.setData({
          name: address.contactName || '',
          phone: address.contactPhone || '',
          detail: address.address || '',
          isDefault: address.isDefault || false
        })
      }
    } catch (e) {
      console.log('加载地址失败', e)
    }
  },

  // 输入事件
  onNameInput(e) { this.setData({ name: e.detail.value }) },
  onPhoneInput(e) { this.setData({ phone: e.detail.value }) },
  onDetailInput(e) { this.setData({ detail: e.detail.value }) },

  // 地区选择
  onRegionChange(e) {
    const region = e.detail.value
    this.setData({
      region,
      province: region[0],
      city: region[1],
      district: region[2]
    })
  },

  // 切换默认地址
  toggleDefault() {
    this.setData({ isDefault: !this.data.isDefault })
  },

  // 保存地址
  async saveAddress() {
    const { name, phone, province, city, district, detail } = this.data

    if (!name.trim()) {
      wx.showToast({ title: '请输入联系人姓名', icon: 'none' })
      return
    }
    if (!phone.trim() || !/^1\d{10}$/.test(phone)) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' })
      return
    }
    if (!detail.trim()) {
      wx.showToast({ title: '请输入详细地址', icon: 'none' })
      return
    }

    const fullAddress = [province, city, district, detail.trim()].filter(Boolean).join('')

    const params = {
      contactName: name.trim(),
      contactPhone: phone.trim(),
      address: fullAddress,
      isDefault: this.data.isDefault ? 1 : 0
    }

    try {
      if (this.data.isEdit) {
        params.id = this.data.id
        await put('/address/wx/update', params)
      } else {
        await post('/address/wx/save', params)
      }
      wx.showToast({ title: '保存成功', icon: 'success' })
      setTimeout(() => {
        wx.navigateBack()
      }, 1000)
    } catch (e) {
      console.log('保存地址失败', e)
    }
  }
})
