// pages/parking/detail.js
const { API } = require('../../config/api.js');
const { get } = require('../../utils/request.js');

Page({
  data: {
    id: null,
    parkingLot: null,
    loading: true,
    markers: []
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ id: options.id });
      this.loadDetail(options.id);
    }
  },

  loadDetail(id) {
    get(`${API.PARKING_DETAIL}/${id}`).then(res => {
      if (res.code === 200) {
        const lot = Object.assign({}, res.data, {
          latitude: Number(res.data.latitude),
          longitude: Number(res.data.longitude)
        });
        // Create marker for the parking lot
        const markers = [{
          id: lot.id,
          latitude: lot.latitude,
          longitude: lot.longitude,
          width: 30,
          height: 30,
          callout: {
            content: lot.name,
            padding: 10,
            borderRadius: 5,
            display: 'ALWAYS'
          }
        }];

        this.setData({
          parkingLot: lot,
          markers: markers,
          loading: false
        });
      } else {
        wx.showToast({ title: res.message, icon: 'none' });
        setTimeout(() => wx.navigateBack(), 1500);
      }
    }).catch(() => {
      wx.showToast({ title: '加载失败', icon: 'none' });
      this.setData({ loading: false });
    });
  },

  handleReserve() {
    const app = getApp();
    if (!app.globalData.isLoggedIn) {
      wx.showModal({
        title: '需要登录',
        content: '请先登录后再预约。',
        success: (res) => {
          if (res.confirm) {
            wx.switchTab({ url: '/pages/profile/index' });
          }
        }
      });
      return;
    }

    wx.navigateTo({
      url: `/pages/reservation/create?parkingId=${this.data.id}&parkingName=${this.data.parkingLot.name}`
    });
  },

  openMap() {
    const lot = this.data.parkingLot;
    if (!lot || !lot.latitude || !lot.longitude) {
      wx.showToast({
        title: '暂无位置信息',
        icon: 'none'
      });
      return;
    }
    wx.openLocation({
      latitude: Number(lot.latitude),
      longitude: Number(lot.longitude),
      name: lot.name,
      address: lot.address
    });
  }
});
