// index.js
const { API } = require('../../config/api.js');
const { get } = require('../../utils/request.js');

// Default Location: Beihai City (Guangxi)
const DEFAULT_LAT = 21.473343;
const DEFAULT_LNG = 109.119254;

Page({
  data: {
    parkingLots: [],
    markers: [],
    latitude: DEFAULT_LAT,
    longitude: DEFAULT_LNG,
    currentAddress: '北海市 (默认)',
    loading: false,
    blueDotPath: ''
  },

  onLoad() {
    this.createBlueDot();
    this.refreshLocationMarker(this.data.latitude, this.data.longitude);
    this.initHomeLocation();
  },

  onShow() {
    const lat = this.data.latitude;
    const lng = this.data.longitude;
    if (typeof lat === 'number' && typeof lng === 'number') {
      this.loadNearby(lat, lng);
    }
  },

  initHomeLocation() {
    const saved = wx.getStorageSync('homeLocation');
    if (saved && saved.latitude && saved.longitude) {
      const lat = Number(saved.latitude);
      const lng = Number(saved.longitude);
      if (!Number.isNaN(lat) && !Number.isNaN(lng)) {
        this.updateLocationAndLoad(lat, lng, saved.address || '已选位置');
        return;
      }
    }

    let platform = '';
    try {
      platform = wx.getSystemInfoSync().platform || '';
    } catch (e) {}

    if (platform === 'devtools') {
      this.updateLocationAndLoad(DEFAULT_LAT, DEFAULT_LNG, '北海市 (默认)');
      return;
    }

    this.initByCurrentLocation();
  },

  initByCurrentLocation() {
    wx.getLocation({
      type: 'gcj02',
      success: (res) => {
        const lat = Number(res.latitude);
        const lng = Number(res.longitude);
        if (!Number.isNaN(lat) && !Number.isNaN(lng)) {
          this.updateLocationAndLoad(lat, lng, '当前位置');
          return;
        }
        this.loadSavedOrDefault();
      },
      fail: (err) => {
        const errMsg = err && err.errMsg ? String(err.errMsg) : '';
        if (errMsg.includes('auth deny') || errMsg.includes('authorize no response')) {
          wx.showModal({
            title: '需要定位权限',
            content: '开启定位后才能在地图上显示当前位置',
            confirmText: '去设置',
            success: (modalRes) => {
              if (modalRes.confirm) {
                wx.openSetting({
                  success: () => {
                    this.initByCurrentLocation();
                  },
                  fail: () => {
                    this.loadSavedOrDefault();
                  }
                });
              } else {
                this.loadSavedOrDefault();
              }
            },
            fail: () => {
              this.loadSavedOrDefault();
            }
          });
          return;
        }

        wx.showToast({ title: '无法获取当前位置', icon: 'none' });
        this.loadSavedOrDefault();
      }
    });
  },

  loadSavedOrDefault() {
    const saved = wx.getStorageSync('homeLocation');
    if (saved && saved.latitude && saved.longitude) {
      const lat = Number(saved.latitude);
      const lng = Number(saved.longitude);
      if (!Number.isNaN(lat) && !Number.isNaN(lng)) {
        this.updateLocationAndLoad(lat, lng, saved.address || '已选位置');
        return;
      }
    }
    this.updateLocationAndLoad(DEFAULT_LAT, DEFAULT_LNG, '北海市 (默认)');
  },

  createBlueDot() {
    const iconPath = '/assets/home-active.png';
    this.blueDotPath = iconPath;
    this.setData({ blueDotPath: iconPath });
  },

  initLocationAndLoad() {
    this.updateLocationAndLoad(DEFAULT_LAT, DEFAULT_LNG, '北海市 (默认)');
  },

  updateLocationAndLoad(lat, lng, address) {
    const updateData = {
      latitude: lat,
      longitude: lng
    };
    if (address) {
      updateData.currentAddress = address;
    }
    this.setData(updateData);
    this.refreshLocationMarker(lat, lng);
    this.loadNearby(lat, lng);
  },

  refreshLocationMarker(lat, lng) {
    const blueDotPath = this.blueDotPath || this.data.blueDotPath;
    const locationMarker = {
      id: 999999,
      latitude: Number(lat),
      longitude: Number(lng),
      width: 28,
      height: 28,
      zIndex: 999,
      anchor: { x: 0.5, y: 0.5 }
    };
    if (blueDotPath) {
      locationMarker.iconPath = blueDotPath;
    }
    this.setData({ markers: [locationMarker] });
  },

  chooseLocation() {
    wx.chooseLocation({
      latitude: this.data.latitude,
      longitude: this.data.longitude,
      success: (res) => {
        if (res.latitude && res.longitude) {
          const address = res.name || res.address || '已选位置';
          this.updateLocationAndLoad(res.latitude, res.longitude, address);
          wx.setStorageSync('homeLocation', { latitude: res.latitude, longitude: res.longitude, address });
          
          // Removed moveToLocation as it causes crashes in simulator
        }
      },
      fail: (err) => {
        console.error('Choose location failed', err);
      }
    });
  },

  loadNearby(latitude, longitude) {
    this.nearbyRequestId = (this.nearbyRequestId || 0) + 1;
    const requestId = this.nearbyRequestId;

    get(API.PARKING_NEARBY, {
      latitude,
      longitude,
      radiusKm: 50 // Increased radius to ensure coverage
    }).then(res => {
      if (requestId !== this.nearbyRequestId) return;
      if (res.code === 200) {
        let list = res.data || [];
        
        // Format data
        list = list.map(item => {
          return {
            ...item,
            distanceKm: item.distanceKm ? Number(item.distanceKm).toFixed(1) : '0.0'
          };
        });

        const markers = list.map(item => ({
          id: item.id,
          latitude: Number(item.latitude),
          longitude: Number(item.longitude),
          title: item.name,
          width: 30,
          height: 30,
          // iconPath: '/assets/marker.png', // Removed to use default marker
          callout: {
            content: `${item.name}\n剩余: ${item.availableSpaces}`,
            padding: 10,
            borderRadius: 5,
            display: 'ALWAYS'
          }
        }));

        const blueDotPath = this.blueDotPath || this.data.blueDotPath;
        if (blueDotPath) {
          markers.push({
            id: 999999,
            latitude: Number(latitude),
            longitude: Number(longitude),
            width: 28,
            height: 28,
            iconPath: blueDotPath,
            zIndex: 999,
            anchor: { x: 0.5, y: 0.5 }
          });
        } else {
          markers.push({
            id: 999999,
            latitude: Number(latitude),
            longitude: Number(longitude),
            width: 30,
            height: 30,
            zIndex: 999
          });
        }

        this.setData({
          parkingLots: list,
          markers: markers,
          loading: false
        });
      } else {
        this.setData({ loading: false });
      }
      wx.stopPullDownRefresh();
    }).catch(() => {
      if (requestId !== this.nearbyRequestId) return;
      this.setData({ loading: false });
      wx.stopPullDownRefresh();
    });
  },

  onMarkerTap(e) {
    const id = e.markerId;
    this.goToDetail({ currentTarget: { dataset: { id } } });
  },

  onRegionChange(e) {
    // Optional: Refresh list when map is dragged significantly
    // if (e.type === 'end') {
    //   const mapCtx = wx.createMapContext('parkingMap');
    //   mapCtx.getCenterLocation({
    //     success: (res) => {
    //       this.loadNearby(res.latitude, res.longitude);
    //     }
    //   })
    // }
  },

  onPullDownRefresh() {
    this.loadNearby(this.data.latitude, this.data.longitude);
  },

  goToDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/parking/detail?id=${id}`
    });
  }
})
