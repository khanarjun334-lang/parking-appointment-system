const app = getApp();

Page({
  data: {
    userInfo: null,
    isLoggedIn: false
  },

  onLoad() {
    if (app.globalData.isLoggedIn) {
      this.setData({
        userInfo: app.globalData.userInfo,
        isLoggedIn: true
      });
    } else {
      // Callback if login is in progress
      app.userInfoReadyCallback = res => {
        this.setData({
          userInfo: res,
          isLoggedIn: true
        });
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
     }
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
      isLoggedIn: false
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
      wx.showToast({ title: '功能开发中，敬请期待', icon: 'none' });
  }
});
