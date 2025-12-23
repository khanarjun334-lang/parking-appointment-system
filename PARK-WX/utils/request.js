const { API_BASE_URL } = require('../config/api.js');

const request = (url, method = 'GET', data = {}, header = {}, params = {}) => {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token');
    if (token) {
      header['satoken'] = token;
      header['Authorization'] = 'Bearer ' + token;
    }

    if (!header['Content-Type']) {
      header['Content-Type'] = 'application/json';
    }

    // 构建带查询参数的URL
    let finalUrl = API_BASE_URL + url;
    if (params && Object.keys(params).length > 0) {
      const queryString = Object.keys(params)
        .filter(key => params[key] !== undefined && params[key] !== null)
        .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(params[key])}`)
        .join('&');
      if (queryString) {
        finalUrl += (url.includes('?') ? '&' : '?') + queryString;
      }
    }

    wx.request({
      url: finalUrl,
      method: method,
      data: data,
      header: header,
      success: (res) => {
        if (res.statusCode === 200) {
          if (res.data.code === 200) {
            resolve(res.data);
          } else {
            if (res.data.code === 401) {
              // Token失效，静默处理，清除登录状态
              wx.removeStorageSync('token');
              wx.removeStorageSync('userInfo');
              // 不显示错误提示，直接reject
              reject(res.data);
              return;
            }
            wx.showToast({
              title: res.data.message || '出错了',
              icon: 'none'
            });
            reject(res.data);
          }
        } else if (res.statusCode === 401) {
          // HTTP 401 状态码，Token失效
          wx.removeStorageSync('token');
          wx.removeStorageSync('userInfo');
          reject({ code: 401, message: '登录已过期' });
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

const post = (url, data = {}, params = {}, header = {}) => {
  return request(url, 'POST', data, header, params);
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
