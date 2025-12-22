const { API } = require('../../config/api.js');
const { get, post } = require('../../utils/request.js');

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
          valueText: c.type === 'amount' ? `¥${c.value}` : `${c.value}折`,
          scopeText: c.scope === 'platform' ? '全平台通用' : '指定停车场',
          progress: c.totalCount === -1 ? '不限量' : `${c.claimedCount || 0}/${c.totalCount}`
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
          valueText: c.type === 'amount' ? `¥${c.value}` : `${c.value}折`,
          scopeText: c.scope === 'platform' ? '全平台通用' : (c.operatorName || '指定停车场'),
          statusText: this.getStatusText(c.status),
          statusClass: this.getStatusClass(c.status)
        }));
        this.setData({ myCoupons: coupons });
      }
    });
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
