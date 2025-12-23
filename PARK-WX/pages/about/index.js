Page({
  data: {
    systemInfo: {
      name: '智慧停车系统',
      version: '1.0.0',
      description: '智慧停车系统是一款便捷的停车预约服务平台，为用户提供附近停车场查询、在线预约车位、扫码入场离场、在线支付等一站式智慧停车服务。',
      features: [
        { icon: '📍', text: '附近停车场查询' },
        { icon: '📅', text: '在线预约车位' },
        { icon: '📱', text: '扫码入场/离场' },
        { icon: '💳', text: '在线支付停车费' },
        { icon: '🎫', text: '优惠券领取使用' }
      ],
      contact: {
        phone: '400-888-8888',
        email: 'support@smartparking.com'
      },
      copyright: '© 2025 智慧停车系统 版权所有'
    }
  },

  onLoad() {
    // 页面加载
  },

  // 拨打客服电话
  callPhone() {
    wx.makePhoneCall({
      phoneNumber: this.data.systemInfo.contact.phone
    })
  },

  // 复制邮箱
  copyEmail() {
    wx.setClipboardData({
      data: this.data.systemInfo.contact.email,
      success: () => {
        wx.showToast({
          title: '邮箱已复制',
          icon: 'success'
        })
      }
    })
  }
})
