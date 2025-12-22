const { API } = require('../../config/api.js');
const { post, get } = require('../../utils/request.js');

function pad2(n) {
  return n.toString().padStart(2, '0');
}

function formatDate(d) {
  return `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`;
}

function formatTime(d) {
  return `${pad2(d.getHours())}:${pad2(d.getMinutes())}`;
}

function parseLocalDateTime(dateStr, timeStr) {
  return new Date(`${dateStr} ${timeStr}:00`.replace(/-/g, '/'));
}

function floorToMinute(d) {
  const x = new Date(d.getTime());
  x.setSeconds(0, 0);
  return x;
}

function addMinutes(d, minutes) {
  return new Date(d.getTime() + minutes * 60 * 1000);
}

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
    endTime: '',
    // 优惠券相关
    applicableCoupons: [],
    selectedCoupon: null,
    showCouponModal: false,
    // 费用预估
    feeEstimate: null,
    feeLoading: false
  },

  onLoad(options) {
    const now = new Date();
    const startDt = addMinutes(floorToMinute(now), 1);
    const endDt = addMinutes(startDt, 60);

    this.setData({
      lotId: options.parkingId,
      lotName: options.parkingName,
      startDate: formatDate(startDt),
      startTime: formatTime(startDt),
      endDate: formatDate(endDt),
      endTime: formatTime(endDt)
    });
    
    this.loadVehicles();
    this.loadFeeEstimate();
  },

  loadVehicles() {
    get(API.USER_VEHICLES).then(res => {
      if (res.code === 200) {
        const vehicles = (res.data || []).map(v => {
          return Object.assign({}, v, {
            plateNumber: v.plateNumber || v.plateNo || v.plate || v.vehiclePlate || ''
          });
        });
        this.setData({ vehicles });
        if (vehicles.length > 0) {
           const defaultIdx = vehicles.findIndex(v => v.isDefault === 1);
           const idx = defaultIdx >= 0 ? defaultIdx : 0;
           this.setData({ 
             vehicleIndex: idx,
             vehiclePlate: vehicles[idx].plateNumber
           });
        }
      }
    });
  },

  // 加载费用预估（包含收费规则和可用优惠券）
  loadFeeEstimate() {
    const { lotId, startDate, startTime, endDate, endTime, selectedCoupon } = this.data;
    if (!lotId || !startDate || !startTime || !endDate || !endTime) return;
    
    const startTimeStr = `${startDate} ${startTime}:00`;
    const endTimeStr = `${endDate} ${endTime}:00`;
    
    const params = {
      lotId,
      startTime: startTimeStr,
      endTime: endTimeStr
    };
    
    if (selectedCoupon) {
      params.couponId = selectedCoupon.id;
    }
    
    this.setData({ feeLoading: true });
    
    // 同时加载费用预估和可用优惠券
    Promise.all([
      get(API.RESERVATION_ESTIMATE_FEE, params),
      get(API.COUPON_APPLICABLE, { lotId, orderAmount: 9999 }) // 先获取所有优惠券，后端会标记是否可用
    ]).then(([feeRes, couponRes]) => {
      if (feeRes.code === 200) {
        this.setData({ feeEstimate: feeRes.data });
      }
      if (couponRes.code === 200) {
        this.setData({ applicableCoupons: couponRes.data || [] });
      }
    }).catch(() => {
      // 忽略错误
    }).finally(() => {
      this.setData({ feeLoading: false });
    });
  },

  showCouponPicker() {
    if (this.data.applicableCoupons.length === 0) {
      wx.showToast({ title: '暂无可用优惠券', icon: 'none' });
      return;
    }
    this.setData({ showCouponModal: true });
  },

  hideCouponPicker() {
    this.setData({ showCouponModal: false });
  },

  selectCoupon(e) {
    const coupon = e.currentTarget.dataset.coupon;
    this.setData({ 
      selectedCoupon: coupon,
      showCouponModal: false
    }, () => {
      // 选择优惠券后重新计算费用
      this.loadFeeEstimate();
    });
  },

  bindVehicleChange(e) {
    const idx = e.detail.value;
    this.setData({
      vehicleIndex: idx,
      vehiclePlate: (this.data.vehicles[idx] && this.data.vehicles[idx].plateNumber) || ''
    });
  },

  normalizeTimes() {
    const now = floorToMinute(new Date());
    let startDt = parseLocalDateTime(this.data.startDate, this.data.startTime);
    if (startDt < now) {
      startDt = now;
    }
    let endDt = parseLocalDateTime(this.data.endDate, this.data.endTime);
    if (endDt <= startDt) {
      endDt = addMinutes(startDt, 60);
    }

    const nextStartDate = formatDate(startDt);
    const nextStartTime = formatTime(startDt);
    const nextEndDate = formatDate(endDt);
    const nextEndTime = formatTime(endDt);

    const changed = (
      nextStartDate !== this.data.startDate ||
      nextStartTime !== this.data.startTime ||
      nextEndDate !== this.data.endDate ||
      nextEndTime !== this.data.endTime
    );

    if (changed) {
      this.setData({
        startDate: nextStartDate,
        startTime: nextStartTime,
        endDate: nextEndDate,
        endTime: nextEndTime,
        selectedCoupon: null // 时间变化时清除已选优惠券
      });
    }
    
    // 时间变化后重新加载费用预估
    this.loadFeeEstimate();
  },

  bindStartDateChange(e) { this.setData({ startDate: e.detail.value }, () => this.normalizeTimes()); },
  bindStartTimeChange(e) { this.setData({ startTime: e.detail.value }, () => this.normalizeTimes()); },
  bindEndDateChange(e) { this.setData({ endDate: e.detail.value }, () => this.normalizeTimes()); },
  bindEndTimeChange(e) { this.setData({ endTime: e.detail.value }, () => this.normalizeTimes()); },
  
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

    const startDt = new Date(start.replace(/-/g, '/'));
    const endDt = new Date(end.replace(/-/g, '/'));
    if (startDt >= endDt) {
       wx.showToast({ title: '结束时间必须晚于开始时间', icon: 'none' });
       return;
    }
    const now = new Date();
    now.setSeconds(0, 0);
    if (startDt < now) {
      wx.showToast({ title: '开始时间不能早于当前时间', icon: 'none' });
      this.normalizeTimes();
      return;
    }

    const data = {
      lotId: this.data.lotId,
      vehiclePlate: this.data.vehiclePlate,
      startTime: start.replace(' ', 'T'),
      endTime: end.replace(' ', 'T')
    };
    
    if (this.data.selectedCoupon) {
      data.couponId = this.data.selectedCoupon.id;
    }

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
