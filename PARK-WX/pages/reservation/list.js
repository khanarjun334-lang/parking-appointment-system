const { API } = require('../../config/api.js');
const { get, post } = require('../../utils/request.js');
const app = getApp();
const POLL_INTERVAL_MS = 2000;
const POLL_TIMEOUT_MS = 120000;

function getStartPointFromHomeLocation() {
  const saved = wx.getStorageSync('homeLocation');
  if (!saved || saved.latitude == null || saved.longitude == null) return null;
  const lat = Number(saved.latitude);
  const lng = Number(saved.longitude);
  if (Number.isNaN(lat) || Number.isNaN(lng)) return null;
  return {
    name: saved.address || '起点',
    latitude: lat,
    longitude: lng
  };
}

function getStartPoint() {
  const fromHome = getStartPointFromHomeLocation();
  if (fromHome) return Promise.resolve(fromHome);

  return new Promise((resolve) => {
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        const lat = Number(res.latitude);
        const lng = Number(res.longitude);
        if (Number.isNaN(lat) || Number.isNaN(lng)) {
          resolve(null);
          return;
        }
        resolve({
          name: '当前位置',
          latitude: lat,
          longitude: lng
        });
      },
      fail: () => resolve(null)
    });
  });
}

function parseLocalDateTime(str) {
  if (!str) return null;
  return new Date(String(str).replace('T', ' ').replace(/-/g, '/'));
}

Page({
  data: {
    reservations: [],
    loading: false,
    polling: false
  },

  onShow() {
    if (app.globalData.isLoggedIn || wx.getStorageSync('token')) {
      this.loadData();
      if (this.data.polling && this._pollOrderNo) {
        this.syncAndRefresh(this._pollOrderNo, true).finally(() => {
          this.resumeStatusPolling();
        });
      }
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

  onHide() {
    this.pauseStatusPolling();
  },

  onUnload() {
    this.stopStatusPolling();
  },

  loadData() {
    if (this.data.loading) {
      return;
    }
    this.setData({
      loading: true
    });
    get(API.RESERVATION_LIST).then((res) => {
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

        const startDt = parseLocalDateTime(item.startTime);
        const now = new Date();
        now.setSeconds(0, 0);
        const isFuture = startDt && startDt >= now;
        const canPay = item.status === 'PENDING';
        const canCancel = isFuture && (item.status === 'PENDING' || item.status === 'PAID');

        return Object.assign({}, item, {
          displayStatus,
          canPay,
          canCancel
        });
      });
      this.setData({
        reservations: list,
        loading: false
      });
      wx.stopPullDownRefresh();
    }).catch(() => {
      this.setData({
        loading: false
      });
      wx.stopPullDownRefresh();
    });
  },

  syncAndRefresh(orderNo, silent) {
    if (!orderNo) return Promise.resolve();
    return get(API.ALIPAY_SANDBOX_SYNC, { orderNo }).then((res) => {
      const d = res && res.data;
      const st = (d && d.status) || (d && d.reservation && d.reservation.status);
      if (!st || st === 'PENDING') {
        return;
      }
      this.stopStatusPolling();
      this.loadData();
      if (!silent) {
        wx.showToast({ title: '支付状态已更新', icon: 'success' });
      }
    }).catch(() => {});
  },

  startStatusPolling(orderNo) {
    if (!orderNo) return;
    this.stopStatusPolling();
    this._pollOrderNo = orderNo;
    this._pollStartAt = Date.now();
    this._pollTick = 0;
    this.setData({ polling: true });
    wx.showToast({ title: '等待支付确认...', icon: 'none', duration: 1200 });

    this.resumeStatusPolling();
  },

  resumeStatusPolling() {
    if (!this.data.polling || !this._pollOrderNo) return;
    if (this._pollTimer) return;
    this._pollTimer = setInterval(() => {
      const startAt = this._pollStartAt || Date.now();
      if (Date.now() - startAt > POLL_TIMEOUT_MS) {
        this.stopStatusPolling();
        return;
      }
      const orderNo = this._pollOrderNo;
      this._pollTick = (this._pollTick || 0) + 1;
      get(`${API.RESERVATION_DETAIL}/order/${orderNo}`).then((res) => {
        const r = res.data;
        const st = r && r.status;
        if (st && st !== 'PENDING') {
          this.stopStatusPolling();
          this.loadData();
          wx.showToast({ title: '支付状态已更新', icon: 'success' });
          return;
        }
        if ((this._pollTick % 5) === 0) {
          this.syncAndRefresh(orderNo, true);
        }
      }).catch(() => {});
    }, POLL_INTERVAL_MS);
  },

  pauseStatusPolling() {
    if (this._pollTimer) {
      clearInterval(this._pollTimer);
      this._pollTimer = null;
    }
  },

  stopStatusPolling() {
    if (this._pollTimer) {
      clearInterval(this._pollTimer);
      this._pollTimer = null;
    }
    if (this.data.polling) {
      this.setData({ polling: false });
    }
    this._pollOrderNo = null;
    this._pollStartAt = null;
    this._pollTick = 0;
  },

  handleOrderTap(e) {
    const lotId = e.currentTarget.dataset.lotid;
    const status = e.currentTarget.dataset.status;
    if (!lotId) {
      wx.showToast({ title: '缺少停车场信息', icon: 'none' });
      return;
    }
    if (status !== 'PAID' && status !== 'active' && status !== 'completed') {
      wx.showToast({ title: '支付后可查看路线', icon: 'none' });
      return;
    }
    wx.showLoading({ title: '加载路线...' });
    get(`${API.PARKING_DETAIL}/${lotId}`).then((res) => {
      const lot = res.data;
      if (!lot || lot.latitude == null || lot.longitude == null) {
        wx.hideLoading();
        wx.showToast({ title: '暂无位置信息', icon: 'none' });
        return;
      }

      const endPoint = {
        name: lot.name || '目的地',
        latitude: Number(lot.latitude),
        longitude: Number(lot.longitude)
      };

      getStartPoint().then((startPoint) => {
        wx.hideLoading();
        if (!startPoint) {
          wx.showModal({
            title: '缺少起点位置',
            content: '无法获取当前位置坐标。请先在首页手动选择当前位置后再查看路线。',
            confirmText: '去首页选择',
            cancelText: '取消',
            success: (rr) => {
              if (!rr.confirm) return;
              wx.switchTab({ url: '/pages/index/index' });
            }
          });
          return;
        }

        const q =
          'startLat=' + encodeURIComponent(String(startPoint.latitude)) +
          '&startLng=' + encodeURIComponent(String(startPoint.longitude)) +
          '&startName=' + encodeURIComponent(String(startPoint.name || '起点')) +
          '&endLat=' + encodeURIComponent(String(endPoint.latitude)) +
          '&endLng=' + encodeURIComponent(String(endPoint.longitude)) +
          '&endName=' + encodeURIComponent(String(endPoint.name || '目的地')) +
          '&endAddress=' + encodeURIComponent(String(lot.address || ''));

        wx.navigateTo({ url: `/pages/route/index?${q}` });
      });
    }).catch(() => {
      wx.hideLoading();
    });
  },

  handlePay(e) {
    const orderNo = e.currentTarget.dataset.orderno;
    const payAmount = e.currentTarget.dataset.payamount;
    if (!orderNo) return;
    wx.showModal({
      title: '确认支付',
      content: `支付订单 ${orderNo}，金额 ￥${payAmount}`,
      success: (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '支付中...' });
        post(API.ALIPAY_SANDBOX_CREATE, {
          orderNo,
          channel: 'alipay',
          amount: payAmount,
          subject: `停车预约订单 ${orderNo}`
        }).then((res) => {
          wx.hideLoading();
          const url = res.data;
          this.startStatusPolling(orderNo);
          wx.showModal({
            title: '已生成支付链接',
            content: `复制链接到浏览器打开完成支付宝沙箱支付：\n${url}\n\n提示：请使用沙箱版支付宝App/沙箱买家账号支付，否则可能出现“ACCOUNT_PAY_APPLY_FAIL”。\n\n支付完成后会自动更新订单状态。`,
            confirmText: '复制链接',
            success: (rr) => {
              if (!rr.confirm) return;
              wx.setClipboardData({
                data: url,
                success: () => {
                  wx.showToast({ title: '已复制', icon: 'success' });
                }
              });
            }
          });
        }).catch(() => {
          wx.hideLoading();
          this.loadData();
        });
      }
    });
  },

  handleCancel(e) {
    const orderNo = e.currentTarget.dataset.orderno;
    if (!orderNo) return;
    wx.showModal({
      title: '取消预约',
      content: `确认取消订单 ${orderNo}？`,
      success: (r) => {
        if (!r.confirm) return;
        wx.showLoading({ title: '取消中...' });
        post(`${API.RESERVATION_CANCEL}/${orderNo}/cancel`, {}).then(() => {
          wx.hideLoading();
          wx.showToast({ title: '已取消', icon: 'success' });
          this.loadData();
        }).catch(() => {
          wx.hideLoading();
        });
      }
    });
  },

  onPullDownRefresh() {
    this.loadData();
  }
});
