const API_BASE_URL = 'http://localhost:8080/api';

const API = {
  LOGIN: '/users/login',
  REGISTER: '/users/register',
  USER_INFO: '/users',
  USER_ME: '/users/me',
  USER_VEHICLES: '/user-vehicles/my',
  SEND_CODE: '/users/send-code',

  PARKING_LIST: '/parking-lots/page',
  PARKING_NEARBY: '/parking-lots/nearby',
  PARKING_DETAIL: '/parking-lots',
  
  RESERVATION_CREATE: '/reservations/place-order',
  RESERVATION_LIST: '/reservations/my',
  RESERVATION_DETAIL: '/reservations',
  RESERVATION_CANCEL: '/reservations',
  PAYMENT_PAY: '/payments/pay',
  ALIPAY_SANDBOX_CREATE: '/payments/alipay/sandbox/create',
  ALIPAY_SANDBOX_SYNC: '/payments/alipay/sandbox/sync',
  
  UPLOAD: '/files/upload'
};

module.exports = {
  API_BASE_URL,
  API
};
