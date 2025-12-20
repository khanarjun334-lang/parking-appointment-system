const { API_BASE_URL } = require('../config/api.js');

const request = (url, method = 'GET', data = {}, header = {}) => {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token');
    if (token) {
      header['satoken'] = token;
      header['Authorization'] = 'Bearer ' + token;
    }

    if (!header['Content-Type']) {
      header['Content-Type'] = 'application/json';
    }

    wx.request({
      url: API_BASE_URL + url,
      method: method,
      data: data,
      header: header,
      success: (res) => {
        if (res.statusCode === 200) {
          if (res.data.code === 200) {
            resolve(res.data);
          } else {
            if (res.data.code === 401) {
              wx.removeStorageSync('token');
            }
            wx.showToast({
              title: res.data.message || '出错了',
              icon: 'none'
            });
            reject(res.data);
          }
        } else {
          wx.showToast({
            title: '网络错误 ' + res.statusCode,
            icon: 'none'
          });
          reject(res);
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '请求失败',
          icon: 'none'
        });
        reject(err);
      }
    });
  });
};

const get = (url, data = {}, header = {}) => {
  return request(url, 'GET', data, header);
};

const post = (url, data = {}, header = {}) => {
  return request(url, 'POST', data, header);
};

const put = (url, data = {}, header = {}) => {
  return request(url, 'PUT', data, header);
};

const del = (url, data = {}, header = {}) => {
  return request(url, 'DELETE', data, header);
};

module.exports = {
  request,
  get,
  post,
  put,
  del
};
