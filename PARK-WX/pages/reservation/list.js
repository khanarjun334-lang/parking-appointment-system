const { API } = require('../../config/api.js');
const { get, post } = require('../../utils/request.js');
const app = getApp();

function parseLocalDateTime(str) {
  if (!str) return null;
  return new Date(String(str).replace('T', ' ').replace(/-/g, '/'));
}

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
          wx.showModal({
            title: '已生成支付链接',
            content: `复制链接到浏览器打开完成支付宝沙箱支付：\n${url}\n\n支付完成后返回本页面下拉刷新查看状态。`,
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
