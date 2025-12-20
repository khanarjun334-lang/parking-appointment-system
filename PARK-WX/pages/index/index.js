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
    currentAddress: '正在定位...',
    loading: false
  },

  onLoad() {
    this.initLocationAndLoad();
  },

    createBlueDot() {
    const fs = wx.getFileSystemManager();
    const filePath = `${wx.env.USER_DATA_PATH}/blue-marker.png`;
    // High quality Blue Pin Marker Base64
    const data = 'iVBORw0KGgoAAAANSUhEUgAAACAAAAAwCAYAAAB1NX85AAAABGdBTUEAALGPC/xhBQAAAAFzUkdCAK7OHOkAAAAEZ0FNQQAAsY8L/GEFAAAACXBIWXMAAA7DAAAOwwHHb6hkAAAEZklEQVRYR+2YTUwcZRjH/8/O7CwLyy5sYQvIg1hKKZRCDW001qQmPPVGE09NMKyJRtOYeDDx0njrhZMmGifd0wZPLXjTeDAmXkz10kRNrFZK+QG1lIVd2N3ZnXn8n2GXfVh2Z5Vd4knO7DzfzP/5v8/7vO8D/2f4XwX+V4F/K/BMbW1t/4MHDz4fGRkZ/V8Fqmpra5u2t7cfdF13wDTNDrfbPeXxeF4ZHx//cVkFqqur39nc3HzLdd12g8EAn88HwzCg6zoMwwDLsqCqKkzThGEYiMVi0DSNzc/P/6yq6u2RkZGxZRU4c+bM45FIZJ/X64XP50NNTQ2qq6vh9XrhcrmgKAo4jgPLsrAsC4ZhwLIsxONxLC8vY35+Hpubm4cGBwdfXFaBxsZG5+zs7C+BQODxmpqa4Pr6etTX16OyshKSJEGWZQiCAM7fT3l5uX0eWJaFqqqIRqOYnZ3F3NwcEonE10ePHv320aNHi8sqcPLkyT+i0ejTfr//qfr6etTU1KCqqgpVVVUQBAFSWQaTzYLMZMDyPDSeB8/zEAQBoigikUjAMAw7h+FwGLOzs4jH498dO3bszNzc3OKyCrS2tn4+Nzd3yufzoba2FnV1daivr0dVVRVkWYbM8xAyGcjJJEhNgyRJEAQBgUAAkiRBVdUdAgvRaBSLi4uIRqNf9/f3f3Xv3r2lZRXw+/29uq4/VlVVBZ/PB5/PB5/PB1mWIYoiBEGASCSQ13U7B5IkQRRFyLIMXdfhcrl2CNi5W1tbmJmZwcTEBIO9PjIyMr6sAk1NTY6qqn2SJNlCVlVVoaKiwq58WZbB8zwEnoecSkFMp+3zQJZlCIJgnwO2bdtC1jQNyWQS09PTmJqaYtD7BwcHHy+rgNfrfSabzT5WUVFhC6mqqoIsy5AkCaIoQhAE8DwPMZWCmkzCMAwIggBBECDLMjjO/q9gG89kMkgkEpiensbExARDvTcyMvLHsgrU1tY+v7m5+azH40FdXR0aGhpQV1cHSZIgCAIEQYAsy+B5HkIqBSWVgmVZ4HkeoiTaQrbgTz/Z0zQNyWQS4+PjmJiYYKi3R0ZGFpdVwOVynVJVtZ3jONTW1qKxsRE1NTWQZRmCIIDneXAcB57nIaZSUNI0MAwDjuMgSRIEQdwhYOfatg1VVTE9PY2xsbF5Xdc7BwcH/1lWAZfL9Yqu609IkgS/34+GhgZUV1dDEEQIggiO48BxHASOh5JKQUmn7RyQJAmiKNpCtm3bQjYMA6qqYnp6GmNjY/OmaXZ+8cUXfyy7gCiKzxiG0cHzPBoaGtDY2AifzweO48DzHASOg5BOQ0mnwTAMeJ6HJEkQBAEcZ//TsA1v2zaSySTGx8cxNja2YBjGq6Ojo48tq4Asy8/ouq7Lsgx/fT3q6+vh8/nAcRx4ngfP8xAyGcjJJAxdhyAIkCQJHMfBtm0YhgHDMHa+x/r6Osbu38fExMS6aZqnBwcH/1hWAf6f4t8K/AdcT0J/QfW6XAAAAABJRU5ErkJggg==';
    try {
      fs.writeFileSync(filePath, data, 'base64');
      this.setData({ blueDotPath: filePath });
    } catch (e) {
      console.error('Failed to create blue marker', e);
    }
  },

  initLocationAndLoad() {
    // Directly use default location (Beihai) to avoid simulator issues
    this.updateLocationAndLoad(DEFAULT_LAT, DEFAULT_LNG, '北海市 (默认)');
    
    // Optionally try to get real location silently, but don't force move if it's far
    // wx.getLocation({
    //   type: 'gcj02',
    //   success: (res) => {
    //     // check distance from Beihai? Or just let user choose manually.
    //     // For now, strictly respect the user's request to default to Beihai.
    //   }
    // });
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
    this.loadNearby(lat, lng);
  },

  chooseLocation() {
    wx.chooseLocation({
      latitude: this.data.latitude,
      longitude: this.data.longitude,
      success: (res) => {
        if (res.latitude && res.longitude) {
          const address = res.name || res.address || '已选位置';
          this.updateLocationAndLoad(res.latitude, res.longitude, address);
          
          // Removed moveToLocation as it causes crashes in simulator
        }
      },
      fail: (err) => {
        console.error('Choose location failed', err);
      }
    });
  },

  loadNearby(latitude, longitude) {
    get(API.PARKING_NEARBY, {
      latitude,
      longitude,
      radiusKm: 50 // Increased radius to ensure coverage
    }).then(res => {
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
          latitude: item.latitude,
          longitude: item.longitude,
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
