const { API } = require('../../config/api.js');
const { get } = require('../../utils/request.js');
const app = getApp();

Page({
  data: {
    reservations: [],
    loading: false
  },

  onShow() {
    if (app.globalData.isLoggedIn || wx.getStorageSync('token')) {
      this.loadData();
    } else {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      });
      this.setData({
        reservations: []
      });
    }
  },

  loadData() {
    if (this.data.loading) {
      return;
    }
    this.setData({
      loading: true
    });
    get(API.RESERVATION_LIST).then((res) => {
      if (res.code === 200) {
        const list = (res.data || []).map((item) => {
          let displayStatus = item.status || '';
          if (item.status === 'PENDING') {
            displayStatus = '待支付';
          } else if (item.status === 'PAID') {
            displayStatus = '已支付';
          } else if (item.status === 'active') {
            displayStatus = '进行中';
          } else if (item.status === 'completed') {
            displayStatus = '已完成';
          } else if (item.status === 'cancelled') {
            displayStatus = '已取消';
          } else if (item.status === 'timeout') {
            displayStatus = '已超时';
          }
          return Object.assign({}, item, {
            displayStatus: displayStatus
          });
        });
        this.setData({
          reservations: list,
          loading: false
        });
      } else {
        this.setData({
          loading: false
        });
      }
      wx.stopPullDownRefresh();
    }).catch(() => {
      this.setData({
        loading: false
      });
      wx.stopPullDownRefresh();
    });
  },

  onPullDownRefresh() {
    this.loadData();
  }
});
