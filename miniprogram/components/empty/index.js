// components/empty/index.js - 空状态组件
Component({
  properties: {
    // 提示文字
    text: {
      type: String,
      value: '暂无数据'
    },
    // 图标类型：cart / order / address / coupon / default
    type: {
      type: String,
      value: 'default'
    }
  },

  data: {
    iconMap: {
      cart: '🛒',
      order: '📋',
      address: '📍',
      coupon: '🎫',
      default: '📭'
    }
  }
})
