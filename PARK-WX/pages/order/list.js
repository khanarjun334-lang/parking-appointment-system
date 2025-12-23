const { API } = require('../../config/api.js');
const { get } = require('../../utils/request.js');
const app = getApp();
const LOT_CACHE_KEY = 'lotCache';

function getLotCache() {
  const c = wx.getStorageSync(LOT_CACHE_KEY);
  if (!c || typeof c !== 'object') return {};
  return c;
}

function setLotCache(cache) {
  wx.setStorageSync(LOT_CACHE_KEY, cache || {});
}

function normalizeLotInfo(lot) {
  if (!lot) return null;
  const id = lot.id != null ? Number(lot.id) : null;
  if (id == null || Number.isNaN(id)) return null;
  return {
    id,
    name: lot.name || '',
    address: lot.address || '',
    latitude: lot.latitude != null ? Number(lot.latitude) : null,
    longitude: lot.longitude != null ? Number(lot.longitude) : null
  };
}

function parseLocalDateTime(str) {
  if (!str) return null;
  return new Date(String(str).replace('T', ' ').replace(/-/g, '/'));
}

function formatDateTime(str) {
  if (!str) return '';
  const date = parseLocalDateTime(str);
  if (!date) return '';
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hour = String(date.getHours()).padStart(2, '0');
  const minute = String(date.getMinutes()).padStart(2, '0');
  return `${year}-${month}-${day} ${hour}:${minute}`;
}

Page({
  data: {
    ordersAll: [],
    orders: [],
    activeFilter: 'history',
    filters: [
      { key: 'history', text: '历史' },
      { key: 'timeout', text: '超时' },
      { key: 'all', text: '全部' }
    ],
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
        ordersAll: [],
        orders: []
      });
    }
  },

  switchFilter(e) {
    const key = e.currentTarget.dataset.key;
    if (!key || key === this.data.activeFilter) return;
    this.setData({ activeFilter: key });
    this.applyFilter(this.data.ordersAll);
  },

  applyFilter(list) {
    const active = this.data.activeFilter;
    let filtered = list || [];
    if (active === 'timeout') {
      filtered = filtered.filter((x) => x.category === 'timeout');
    } else if (active === 'history') {
      filtered = filtered.filter((x) => x.category === 'history');
    }
    this.setData({ orders: filtered });
  },

  loadData() {
    if (this.data.loading) return;
    this.setData({ loading: true });
    get(API.RESERVATION_LIST).then((res) => {
      const now = new Date();
      now.setSeconds(0, 0);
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
          displayStatus = '超时未支付';
        }

        const startDt = parseLocalDateTime(item.startTime);
        const endDt = parseLocalDateTime(item.endTime);
        const isFuture = startDt && startDt >= now;
        const isExpired = (endDt && endDt < now) || (startDt && startDt < now && item.status === 'PENDING');

        if (item.status === 'PAID' && isFuture) {
          displayStatus = '已支付待使用';
        }
        if (item.status === 'PENDING' && isExpired) {
          displayStatus = '超时未支付';
        }

        let category = 'history';
        if (item.status === 'timeout' || (item.status === 'PENDING' && isExpired)) {
          category = 'timeout';
        } else if (
          item.status === 'completed' ||
          item.status === 'cancelled' ||
          item.status === 'active' ||
          (item.status === 'PAID' && endDt && endDt < now)
        ) {
          category = 'history';
        } else {
          category = 'active';
        }

        return Object.assign({}, item, {
          displayStatus,
          category,
          // 格式化实际入场/出场时间
          formattedActualEntryTime: item.actualEntryTime ? formatDateTime(item.actualEntryTime) : null,
          formattedActualExitTime: item.actualExitTime ? formatDateTime(item.actualExitTime) : null,
          // 格式化退款/补缴金额
          hasRefund: item.refundAmount && parseFloat(item.refundAmount) > 0,
          hasSurcharge: item.surchargeAmount && parseFloat(item.surchargeAmount) > 0,
          formattedRefundAmount: item.refundAmount ? parseFloat(item.refundAmount).toFixed(2) : null,
          formattedSurchargeAmount: item.surchargeAmount ? parseFloat(item.surchargeAmount).toFixed(2) : null,
          formattedFinalAmount: item.finalAmount ? parseFloat(item.finalAmount).toFixed(2) : null
        });
      }).filter((item) => item.category !== 'active');
      const withLot = this.applyLotInfo(list);
      this.setData({
        ordersAll: withLot,
        loading: false
      });
      this.applyFilter(withLot);
      this.enrichLotInfo(withLot);
      wx.stopPullDownRefresh();
    }).catch(() => {
      this.setData({ loading: false });
      wx.stopPullDownRefresh();
    });
  },

  applyLotInfo(list) {
    const cache = getLotCache();
    return (list || []).map((x) => {
      const lotId = x && x.lotId != null ? Number(x.lotId) : null;
      const lot = lotId != null ? cache[lotId] : null;
      if (!lot) return x;
      return Object.assign({}, x, {
        lotName: lot.name || '',
        lotAddress: lot.address || '',
        lotLatitude: lot.latitude,
        lotLongitude: lot.longitude
      });
    });
  },

  enrichLotInfo(list) {
    const cache = getLotCache();
    const ids = Array.from(new Set((list || []).map((x) => (x && x.lotId != null ? Number(x.lotId) : null)).filter((x) => x != null && !Number.isNaN(x))));
    const missing = ids.filter((id) => !cache[id]);
    if (missing.length === 0) return;

    Promise.all(
      missing.map((id) =>
        get(`${API.PARKING_DETAIL}/${id}`).then((res) => normalizeLotInfo(res.data)).catch(() => null)
      )
    ).then((lots) => {
      let changed = false;
      (lots || []).forEach((lot) => {
        if (!lot) return;
        cache[lot.id] = lot;
        changed = true;
      });
      if (changed) {
        setLotCache(cache);
        const ordersAll = this.applyLotInfo(this.data.ordersAll);
        this.setData({
          ordersAll
        });
        this.applyFilter(ordersAll);
      }
    });
  },

  onPullDownRefresh() {
    this.loadData();
  }
});
