const app = getApp();
const { request } = require('../../utils/request');
const { API } = require('../../config/api');

Page({
  data: {
    balance: '0.00',
    selectedAmount: null,
    customAmount: '',
    amountOptions: [
      { value: 10, label: '10元' },
      { value: 20, label: '20元' },
      { value: 50, label: '50元' },
      { value: 100, label: '100元' },
      { value: 200, label: '200元' },
      { value: 500, label: '500元' }
    ],
    isLoading: false
  },

  onLoad() {
    this.fetchBalance();
  },

  onShow() {
    this.fetchBalance();
  },

  // 获取当前余额
  fetchBalance() {
    request(API.ACCOUNT_BALANCE, 'GET').then(res => {
      if (res.code === 200) {
        this.setData({
          balance: parseFloat(res.data || 0).toFixed(2)
        });
      }
    }).catch(err => {
      console.error('获取余额失败:', err);
    });
  },

  // 选择预设金额
  selectAmount(e) {
    const amount = e.currentTarget.dataset.amount;
    this.setData({
      selectedAmount: amount,
      customAmount: ''
    });
  },

  // 输入自定义金额
  onCustomAmountInput(e) {
    const value = e.detail.value;
    // 只允许数字和小数点
    const filtered = value.replace(/[^\d.]/g, '');
    this.setData({
      customAmount: filtered,
      selectedAmount: null
    });
  },

  // 获取充值金额
  getRechargeAmount() {
    if (this.data.selectedAmount) {
      return this.data.selectedAmount;
    }
    if (this.data.customAmount) {
      const amount = parseFloat(this.data.customAmount);
      if (!isNaN(amount) && amount > 0) {
        return amount;
      }
    }
    return null;
  },

  // 发起充值
  handleRecharge() {
    const amount = this.getRechargeAmount();
    
    if (!amount) {
      wx.showToast({
        title: '请选择或输入充值金额',
        icon: 'none'
      });
      return;
    }

    if (amount < 1) {
      wx.showToast({
        title: '充值金额不能小于1元',
        icon: 'none'
      });
      return;
    }

    if (amount > 10000) {
      wx.showToast({
        title: '单次充值金额不能超过10000元',
        icon: 'none'
      });
      return;
    }

    this.setData({ isLoading: true });

    // 调用后端充值接口
    request(API.ACCOUNT_RECHARGE, 'POST', {
      amount: amount,
      channel: 'wechat'
    }).then(res => {
      if (res.code === 200 && res.data) {
        // 调用微信支付
        this.callWechatPay(res.data);
      } else {
        wx.showToast({
          title: res.message || '充值失败',
          icon: 'none'
        });
        this.setData({ isLoading: false });
      }
    }).catch(err => {
      console.error('充值请求失败:', err);
      wx.showToast({
        title: '网络错误，请重试',
        icon: 'none'
      });
      this.setData({ isLoading: false });
    });
  },

  // 调用微信支付
  callWechatPay(paymentData) {
    // 开发环境模拟支付 - 后端已直接完成充值，这里只是确认提示
    wx.showModal({
      title: '模拟支付',
      content: `确认支付 ${this.getRechargeAmount()} 元？`,
      success: (res) => {
        if (res.confirm) {
          this.onPaySuccess();
        } else {
          this.onPayFail({ errMsg: '用户取消支付' });
        }
      }
    });
  },

  // 支付成功
  onPaySuccess() {
    this.setData({ isLoading: false });
    wx.showToast({
      title: '充值成功',
      icon: 'success'
    });
    // 刷新余额
    this.fetchBalance();
    // 清空选择
    this.setData({
      selectedAmount: null,
      customAmount: ''
    });
  },

  // 支付失败
  onPayFail(err) {
    this.setData({ isLoading: false });
    console.error('支付失败:', err);
    wx.showToast({
      title: '支付取消',
      icon: 'none'
    });
  }
});
