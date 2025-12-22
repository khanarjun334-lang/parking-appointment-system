function toNum(v) {
  const n = Number(v);
  return Number.isNaN(n) ? null : n;
}

function decodePolyline(polylineStr) {
  // 高德返回的 polyline 形如: "lng,lat;lng,lat;..."（也可能多段用 | 分隔）
  if (!polylineStr) return [];
  const segments = String(polylineStr).split('|');
  const points = [];
  segments.forEach(seg => {
    String(seg)
      .split(';')
      .map(s => s.trim())
      .filter(Boolean)
      .forEach(pair => {
        const [lngStr, latStr] = pair.split(',');
        const lng = toNum(lngStr);
        const lat = toNum(latStr);
        if (lat != null && lng != null) {
          points.push({ latitude: lat, longitude: lng });
        }
      });
  });
  return points;
}

function formatDistance(meters) {
  const m = Number(meters);
  if (Number.isNaN(m)) return '';
  if (m < 1000) return `${Math.round(m)}m`;
  return `${(m / 1000).toFixed(1)}km`;
}

function formatDuration(seconds) {
  const s = Number(seconds);
  if (Number.isNaN(s)) return '';
  const mins = Math.round(s / 60);
  if (mins < 60) return `${mins}分钟`;
  const h = Math.floor(mins / 60);
  const m = mins % 60;
  return `${h}小时${m}分钟`;
}

Page({
  data: {
    startLat: null,
    startLng: null,
    startName: '起点',

    endLat: null,
    endLng: null,
    endName: '目的地',
    endAddress: '',

    centerLat: 0,
    centerLng: 0,

    markers: [],
    polyline: [],
    includePoints: [],

    distanceText: '',
    durationText: ''
  },

  onLoad(options) {
    const startLat = toNum(options.startLat);
    const startLng = toNum(options.startLng);
    const endLat = toNum(options.endLat);
    const endLng = toNum(options.endLng);

    const startName = options.startName ? decodeURIComponent(options.startName) : '起点';
    const endName = options.endName ? decodeURIComponent(options.endName) : '目的地';
    const endAddress = options.endAddress ? decodeURIComponent(options.endAddress) : '';

    if (startLat == null || startLng == null || endLat == null || endLng == null) {
      wx.showToast({ title: '路线参数缺失', icon: 'none' });
      this.setData({
        startName,
        endName,
        endAddress
      });
      return;
    }

    const centerLat = (startLat + endLat) / 2;
    const centerLng = (startLng + endLng) / 2;

    this.setData({
      startLat,
      startLng,
      startName,
      endLat,
      endLng,
      endName,
      endAddress,
      centerLat,
      centerLng
    });

    this.refreshMarkers();
    this.loadAmapRoute();
  },

  refreshMarkers() {
    const { startLat, startLng, startName, endLat, endLng, endName } = this.data;
    const markers = [];
    if (startLat != null && startLng != null) {
      markers.push({
        id: 1,
        latitude: startLat,
        longitude: startLng,
        title: startName,
        width: 28,
        height: 28,
        anchor: { x: 0.5, y: 1 }
      });
    }
    if (endLat != null && endLng != null) {
      markers.push({
        id: 2,
        latitude: endLat,
        longitude: endLng,
        title: endName,
        width: 28,
        height: 28,
        anchor: { x: 0.5, y: 1 }
      });
    }
    this.setData({ markers });
  },

  loadAmapRoute() {
    const { startLat, startLng, endLat, endLng } = this.data;

    // 开发测试：硬编码高德 WebService Key（上线前请改为配置/后端代理）
    const AMAP_KEY = '46cad9f1d00677afc4f62f97b34777ae';

    wx.showLoading({ title: '规划路线...' });

    wx.request({
      url: 'https://restapi.amap.com/v3/direction/driving',
      method: 'GET',
      data: {
        key: AMAP_KEY,
        origin: `${startLng},${startLat}`,
        destination: `${endLng},${endLat}`,
        extensions: 'base'
      },
      success: (res) => {
        wx.hideLoading();
        const data = res && res.data;
        if (!data || String(data.status) !== '1') {
          wx.showToast({ title: '路线规划失败', icon: 'none' });
          return;
        }

        const route = data.route;
        const paths = route && route.paths;
        const firstPath = paths && paths[0];
        const steps = firstPath && firstPath.steps;
        if (!steps || !steps.length) {
          wx.showToast({ title: '未找到可用路线', icon: 'none' });
          return;
        }

        const points = [];
        steps.forEach((st) => {
          const p = decodePolyline(st.polyline);
          p.forEach(x => points.push(x));
        });

        if (!points.length) {
          wx.showToast({ title: '路线解析失败', icon: 'none' });
          return;
        }

        const distanceText = firstPath && firstPath.distance ? formatDistance(firstPath.distance) : '';
        const durationText = firstPath && firstPath.duration ? formatDuration(firstPath.duration) : '';

        this.setData({
          polyline: [
            {
              points,
              color: '#007AFF',
              width: 6
            }
          ],
          includePoints: points,
          distanceText,
          durationText
        });

        // 地图视野适配
        const ctx = wx.createMapContext('routeMap');
        ctx.includePoints({
          points: points.slice(0, 2000),
          padding: [60, 60, 260, 60]
        });
      },
      fail: () => {
        wx.hideLoading();
        wx.showToast({ title: '网络请求失败', icon: 'none' });
      }
    });
  },

  openDestination() {
    const { endLat, endLng, endName, endAddress } = this.data;
    if (endLat == null || endLng == null) {
      wx.showToast({ title: '暂无目的地', icon: 'none' });
      return;
    }
    wx.openLocation({
      latitude: Number(endLat),
      longitude: Number(endLng),
      name: endName || '目的地',
      address: endAddress || ''
    });
  }
});
