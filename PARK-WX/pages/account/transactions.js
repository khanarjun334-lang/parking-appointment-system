const app = getApp();
const { request } = require('../../utils/request');
const { API } = require('../../config/api');

Page({
  data: {
    transactions: [],
    currentType: 'all',
    typeOptions: [
      { value: 'all', label: '全部' },
      { value: 'recharge', label: '充值' },
      { value: 'payment', label: '支付' },
      { value: 'refund', label: '退款' },
      { value: 'surcharge', label: '补缴' }
    ],
    currentPage: 1,
    pageSize: 20,
    hasMore: true,
    isLoading: false,
    isRefreshing: false
  },

  onLoad() {
    this.fetchTransactions(true);
  },

  onShow() {
    // 页面显示时刷新数据
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.setData({ isRefreshing: true });
    this.fetchTransactions(true).finally(() => {
      wx.stopPullDownRefresh();
      this.setData({ isRefreshing: false });
    });
  },

  // 上拉加载更多
  onReachBottom() {
    if (this.data.hasMore && !this.data.isLoading) {
      this.fetchTransactions(false);
    }
  },

  // 切换交易类型
  onTypeChange(e) {
    const type = e.currentTarget.dataset.type;
    if (type !== this.data.currentType) {
      this.setData({
        currentType: type,
        transactions: [],
        currentPage: 1,
        hasMore: true
      });
      this.fetchTransactions(true);
    }
  },

  // 获取交易记录
  fetchTransactions(refresh = false) {
    if (this.data.isLoading) return Promise.resolve();

    this.setData({ isLoading: true });

    const params = {
      current: refresh ? 1 : this.data.currentPage,
      size: this.data.pageSize
    };

    // 如果不是全部，添加类型筛选
    if (this.data.currentType !== 'all') {
      params.type = this.data.currentType;
    }

    return request(API.ACCOUNT_TRANSACTIONS, 'GET', {}, {}, params).then(res => {
      if (res.code === 200 && res.data) {
        const records = res.data.records || [];
        const formattedRecords = records.map(item => this.formatTransaction(item));
        
        if (refresh) {
          this.setData({
            transactions: formattedRecords,
            currentPage: 2,
            hasMore: records.length >= this.data.pageSize
          });
        } else {
          this.setData({
            transactions: [...this.data.transactions, ...formattedRecords],
            currentPage: this.data.currentPage + 1,
            hasMore: records.length >= this.data.pageSize
          });
        }
      }
    }).catch(err => {
      console.error('获取交易记录失败:', err);
      wx.showToast({
        title: '获取记录失败',
        icon: 'none'
      });
    }).finally(() => {
      this.setData({ isLoading: false });
    });
  },

  // 格式化交易记录
  formatTransaction(item) {
    const typeMap = {
      'recharge': { label: '充值', icon: '💰', color: '#52c41a' },
      'payment': { label: '支付', icon: '💳', color: '#ff4d4f' },
      'refund': { label: '退款', icon: '↩️', color: '#52c41a' },
      'surcharge': { label: '补缴', icon: '⏰', color: '#ff4d4f' }
    };

    const typeInfo = typeMap[item.transType] || { label: '其他', icon: '📝', color: '#666' };
    const isIncome = item.transType === 'recharge' || item.transType === 'refund';

    return {
      ...item,
      typeLabel: typeInfo.label,
      typeIcon: typeInfo.icon,
      typeColor: typeInfo.color,
      amountPrefix: isIncome ? '+' : '-',
      amountColor: isIncome ? '#52c41a' : '#ff4d4f',
      formattedAmount: parseFloat(item.amount).toFixed(2),
      formattedTime: this.formatTime(item.createTime),
      formattedBalanceAfter: parseFloat(item.balanceAfter || 0).toFixed(2)
    };
  },

  // 格式化时间
  formatTime(timeStr) {
    if (!timeStr) return '';
    const date = new Date(timeStr);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hour = String(date.getHours()).padStart(2, '0');
    const minute = String(date.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day} ${hour}:${minute}`;
  },

  // 跳转到充值页面
  navigateToRecharge() {
    wx.navigateTo({ url: '/pages/account/recharge' });
  }
});
