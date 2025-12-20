const { API } = require('../../config/api.js');
const { post } = require('../../utils/request.js');

Page({
  data: {
    username: '',
    password: '',
    mobile: '',
    // registrationCode removed for normal users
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

  onMobileChange(e) {
    this.setData({
      mobile: e.detail.value
    });
  },

  handleRegister() {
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

    // Default registration without code (implies normal user role)
    post(API.REGISTER, {
      username: this.data.username,
      password: this.data.password,
      mobile: this.data.mobile
    }).then(() => {
      this.setData({
        loading: false
      });
      wx.showToast({
        title: '注册成功，请登录'
      });
      setTimeout(() => {
        wx.navigateBack();
      }, 1000);
    }).catch(() => {
      this.setData({
        loading: false
      });
    });
  }
});
