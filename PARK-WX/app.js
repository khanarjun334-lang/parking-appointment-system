const { API } = require('./config/api.js');
const { get } = require('./utils/request.js');

App({
  onLaunch() {
    const token = wx.getStorageSync('token');
    if (token) {
      this.getUserInfo();
    }
  },

  getUserInfo() {
    return new Promise((resolve, reject) => {
      get(API.USER_ME).then(res => {
        if (res.code === 200) {
          this.globalData.userInfo = res.data;
          this.globalData.isLoggedIn = true;
          if (this.userInfoReadyCallback) {
            this.userInfoReadyCallback(res.data);
          }
          resolve(res.data);
        } else {
          // Token might be invalid
          wx.removeStorageSync('token');
          this.globalData.isLoggedIn = false;
          this.globalData.userInfo = null;
          reject(res.message);
        }
      }).catch(err => {
        // Network error or other
        reject(err);
      });
    });
  },

  globalData: {
    userInfo: null,
    isLoggedIn: false
  }
})
