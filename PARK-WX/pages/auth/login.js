const { API } = require('../../config/api.js');
const { post } = require('../../utils/request.js');
const app = getApp();

Page({
  data: {
    username: '',
    password: '',
    loading: false
  },

  onUsernameChange(e) {
    this.setData({
      username: e.detail.value
    });
  },

  onPasswordChange(e) {
    this.setData({
      password: e.detail.value
    });
  },

  handleLogin() {
    if (!this.data.username || !this.data.password) {
      wx.showToast({
        title: '请输入用户名和密码',
        icon: 'none'
      });
      return;
    }

    this.setData({
      loading: true
    });

    post(API.LOGIN, {
      username: this.data.username,
      password: this.data.password
    }).then((res) => {
      const token = res.data;
      wx.setStorageSync('token', token);
      app.getUserInfo().then(() => {
        this.setData({
          loading: false
        });
        wx.showToast({
          title: '登录成功'
        });
        wx.switchTab({
          url: '/pages/index/index'
        });
      }).catch(() => {
        this.setData({
          loading: false
        });
        wx.showToast({
          title: '获取用户信息失败',
          icon: 'none'
        });
      });
    }).catch(() => {
      this.setData({
        loading: false
      });
    });
  },

  goRegister() {
    wx.navigateTo({
      url: '/pages/auth/register'
    });
  }
});
