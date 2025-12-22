const { API } = require('../../config/api.js');
const { get, post } = require('../../utils/request.js');

// 格式化日期时间，只显示日期部分
function formatDateTime(dateStr) {
  if (!dateStr) return '';
  // 处理 "2025-01-01 00:00:00" 或 "2025-01-01T00:00:00" 格式
  const date = dateStr.split(' ')[0].split('T')[0];
  return date;
}

// 格式化有效期显示
function formatValidTime(startTime, endTime) {
  const start = formatDateTime(startTime);
  const end = formatDateTime(endTime);
  if (start && end) {
    return `${start} 至 ${end}`;
  }
  if (end) {
    return `${end} 前有效`;
  }
  return '长期有效';
}

Page({
  data: {
    activeTab: 0,
    tabs: ['可领取', '我的优惠券'],
    claimableCoupons: [],
    myCoupons: [],
    loading: false
  },

  onLoad() {
    this.loadClaimableCoupons();
    this.loadMyCoupons();
  },

  onShow() {
    this.loadMyCoupons();
  },

  onPullDownRefresh() {
    Promise.all([
      this.loadClaimableCoupons(),
      this.loadMyCoupons()
    ]).finally(() => {
      wx.stopPullDownRefresh();
    });
  },

  switchTab(e) {
    const index = e.currentTarget.dataset.index;
    this.setData({ activeTab: index });
  },

  loadClaimableCoupons() {
    this.setData({ loading: true });
    return get(API.COUPON_CLAIMABLE).then(res => {
      if (res.code === 200) {
        const coupons = (res.data || []).map(c => ({
          ...c,
          typeText: c.type === 'amount' ? '满减券' : '折扣券',
          valueText: this.formatCouponValue(c.type, c.value),
          scopeText: c.scope === 'platform' ? '全平台通用' : '指定停车场',
          progress: c.totalCount === -1 ? '不限量' : `${c.claimedCount || 0}/${c.totalCount}`,
          validTimeText: formatValidTime(c.startTime, c.endTime)
        }));
        this.setData({ claimableCoupons: coupons });
      }
    }).finally(() => {
      this.setData({ loading: false });
    });
  },

  loadMyCoupons() {
    return get(API.COUPON_MY_DETAIL).then(res => {
      if (res.code === 200) {
        const coupons = (res.data || []).map(c => ({
          ...c,
          typeText: c.type === 'amount' ? '满减券' : '折扣券',
          valueText: this.formatCouponValue(c.type, c.value),
          scopeText: c.scope === 'platform' ? '全平台通用' : (c.operatorName || '指定停车场'),
          statusText: this.getStatusText(c.status),
          statusClass: this.getStatusClass(c.status),
          validTimeText: formatValidTime(c.startTime, c.endTime)
        }));
        this.setData({ myCoupons: coupons });
      }
    });
  },

  // 格式化优惠券面值显示
  formatCouponValue(type, value) {
    if (type === 'amount') {
      return `¥${value}`;
    } else {
      // 折扣券：value 表示打几折
      // 如果 value >= 10，认为是百分比（如90表示9折）
      // 如果 value < 10，认为是直接的折扣值（如9表示9折）
      let discount;
      if (value >= 10) {
        discount = value / 10; // 90 -> 9折
      } else {
        discount = value; // 9 -> 9折
      }
      return `${discount}折`;
    }
  },

  getStatusText(status) {
    switch (status) {
      case 'unused': return '未使用';
      case 'used': return '已使用';
      case 'expired': return '已过期';
      default: return status;
    }
  },

  getStatusClass(status) {
    switch (status) {
      case 'unused': return 'status-unused';
      case 'used': return 'status-used';
      case 'expired': return 'status-expired';
      default: return '';
    }
  },

  claimCoupon(e) {
    const couponId = e.currentTarget.dataset.id;
    wx.showLoading({ title: '领取中...' });
    post(API.COUPON_CLAIM, null, { couponId }).then(res => {
      wx.hideLoading();
      if (res.code === 200) {
        wx.showToast({ title: '领取成功', icon: 'success' });
        this.loadClaimableCoupons();
        this.loadMyCoupons();
      } else {
        wx.showToast({ title: res.message || '领取失败', icon: 'none' });
      }
    }).catch(() => {
      wx.hideLoading();
      wx.showToast({ title: '领取失败', icon: 'none' });
    });
  }
});
