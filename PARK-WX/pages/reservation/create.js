const { API } = require('../../config/api.js');
const { post, get } = require('../../utils/request.js');

Page({
  data: {
    lotId: null,
    lotName: '',
    vehicles: [],
    vehicleIndex: -1,
    vehiclePlate: '',
    startDate: '',
    startTime: '',
    endDate: '',
    endTime: ''
  },

  onLoad(options) {
    const now = new Date();
    // Round to next hour?
    
    const year = now.getFullYear();
    const month = (now.getMonth() + 1).toString().padStart(2, '0');
    const day = now.getDate().toString().padStart(2, '0');
    const hour = now.getHours().toString().padStart(2, '0');
    const minute = now.getMinutes().toString().padStart(2, '0');
    
    const nextHour = (now.getHours() + 1) % 24;
    const nextHourStr = nextHour.toString().padStart(2, '0');
    
    this.setData({
      lotId: options.parkingId,
      lotName: options.parkingName,
      startDate: `${year}-${month}-${day}`,
      startTime: `${hour}:${minute}`,
      endDate: `${year}-${month}-${day}`,
      endTime: `${nextHourStr}:${minute}`
    });
    
    this.loadVehicles();
  },

  loadVehicles() {
    get(API.USER_VEHICLES).then(res => {
      if (res.code === 200) {
        this.setData({ vehicles: res.data });
        if (res.data.length > 0) {
           // Find default or select first
           const defaultIdx = res.data.findIndex(v => v.isDefault === 1);
           const idx = defaultIdx >= 0 ? defaultIdx : 0;
           this.setData({ 
             vehicleIndex: idx,
             vehiclePlate: res.data[idx].plateNumber
           });
        }
      }
    });
  },

  bindVehicleChange(e) {
    const idx = e.detail.value;
    this.setData({
      vehicleIndex: idx,
      vehiclePlate: this.data.vehicles[idx].plateNumber
    });
  },

  bindStartDateChange(e) { this.setData({ startDate: e.detail.value }); },
  bindStartTimeChange(e) { this.setData({ startTime: e.detail.value }); },
  bindEndDateChange(e) { this.setData({ endDate: e.detail.value }); },
  bindEndTimeChange(e) { this.setData({ endTime: e.detail.value }); },
  
  bindPlateInput(e) {
      this.setData({ vehiclePlate: e.detail.value });
  },

  submitReservation() {
    if (!this.data.vehiclePlate) {
      wx.showToast({ title: '请输入车牌号', icon: 'none' });
      return;
    }
    
    const start = `${this.data.startDate} ${this.data.startTime}:00`;
    const end = `${this.data.endDate} ${this.data.endTime}:00`;

    // Simple validation
    if (new Date(start.replace(/-/g, '/')) >= new Date(end.replace(/-/g, '/'))) {
       wx.showToast({ title: '结束时间必须晚于开始时间', icon: 'none' });
       return;
    }

    const data = {
      lotId: this.data.lotId,
      vehiclePlate: this.data.vehiclePlate,
      startTime: start.replace(' ', 'T'), // ISO format might be needed
      endTime: end.replace(' ', 'T')
    };

    wx.showLoading({ title: '提交中...' });
    post(API.RESERVATION_CREATE, data).then(res => {
      wx.hideLoading();
      if (res.code === 200) {
        wx.showToast({ title: '预约成功', icon: 'success' });
        setTimeout(() => {
          wx.switchTab({ url: '/pages/reservation/list' });
        }, 1500);
      } else {
        wx.showToast({ title: res.message, icon: 'none' });
      }
    }).catch(err => {
      wx.hideLoading();
      wx.showToast({ title: '提交失败', icon: 'none' });
    });
  }
});
