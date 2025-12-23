const app = getApp();
const { request } = require('../../utils/request');
const { API } = require('../../config/api');

Page({
  data: {
    userInfo: null,
    isLoggedIn: false,
    accountBalance: '0.00',
    couponCount: 0
  },

  onLoad() {
    if (app.globalData.isLoggedIn) {
      this.setData({
        userInfo: app.globalData.userInfo,
        isLoggedIn: true
      });
      this.fetchAccountBalance();
      this.fetchCouponCount();
    } else {
      // Callback if login is in progress
      app.userInfoReadyCallback = res => {
        this.setData({
          userInfo: res,
          isLoggedIn: true
        });
        this.fetchAccountBalance();
        this.fetchCouponCount();
      };
    }
  },
  
  onShow() {
     // Refresh data if needed
     if (app.globalData.isLoggedIn) {
         this.setData({
             userInfo: app.globalData.userInfo,
             isLoggedIn: true
         });
         this.fetchAccountBalance();
         this.fetchCouponCount();
     }
  },

  // 获取账户余额
  fetchAccountBalance() {
    request(API.ACCOUNT_BALANCE, 'GET').then(res => {
      if (res.code === 200) {
        const balance = res.data || 0;
        this.setData({
          accountBalance: parseFloat(balance).toFixed(2)
        });
      }
    }).catch(err => {
      // Token失效时静默处理，重置登录状态
      if (err && err.code === 401) {
        this.handleTokenExpired();
        return;
      }
      console.error('获取余额失败:', err);
    });
  },

  // 获取优惠券数量
  fetchCouponCount() {
    request(API.COUPON_MY, 'GET', {}, {}, { status: 'unused' }).then(res => {
      if (res.code === 200 && res.data) {
        this.setData({
          couponCount: res.data.length || 0
        });
      }
    }).catch(err => {
      // Token失效时静默处理
      if (err && err.code === 401) {
        return;
      }
      console.error('获取优惠券数量失败:', err);
    });
  },

  // Token过期处理
  handleTokenExpired() {
    wx.removeStorageSync('token');
    wx.removeStorageSync('userInfo');
    app.globalData.isLoggedIn = false;
    app.globalData.userInfo = null;
    this.setData({
      userInfo: null,
      isLoggedIn: false,
      accountBalance: '0.00',
      couponCount: 0
    });
  },

  handleLogin() {
    wx.navigateTo({
      url: '/pages/auth/login'
    });
  },

  handleLogout() {
    wx.removeStorageSync('token');
    app.globalData.isLoggedIn = false;
    app.globalData.userInfo = null;
    this.setData({
      userInfo: null,
      isLoggedIn: false,
      accountBalance: '0.00',
      couponCount: 0
    });
  },

  navigateToVehicles() {
    // wx.navigateTo({ url: '/pages/vehicles/index' });
    wx.showToast({ title: '功能开发中，敬请期待', icon: 'none' });
  },
  
  navigateToReservations() {
    wx.switchTab({ url: '/pages/reservation/list' });
  },

  navigateToCoupons() {
      wx.navigateTo({ url: '/pages/coupon/list' });
  },

  // 跳转到充值页面
  navigateToRecharge() {
    wx.navigateTo({ url: '/pages/account/recharge' });
  },

  // 跳转到交易记录页面
  navigateToTransactions() {
    wx.navigateTo({ url: '/pages/account/transactions' });
  }
});
