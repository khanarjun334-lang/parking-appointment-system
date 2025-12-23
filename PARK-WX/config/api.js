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
  RESERVATION_ESTIMATE_FEE: '/reservations/estimate-fee',
  PAYMENT_PAY: '/payments/pay',
  ALIPAY_SANDBOX_CREATE: '/payments/alipay/sandbox/create',
  ALIPAY_SANDBOX_SYNC: '/payments/alipay/sandbox/sync',
  
  // 优惠券相关接口
  COUPON_CLAIMABLE: '/coupons/claimable',
  COUPON_CLAIM: '/user-coupons/claim',
  COUPON_MY: '/user-coupons/my',
  COUPON_MY_DETAIL: '/user-coupons/my/detail',
  COUPON_APPLICABLE: '/user-coupons/applicable',
  
  // 账户相关接口
  ACCOUNT_BALANCE: '/account/balance',
  ACCOUNT_RECHARGE: '/account/recharge',
  ACCOUNT_TRANSACTIONS: '/account/transactions',
  
  UPLOAD: '/files/upload'
};

module.exports = {
  API_BASE_URL,
  API
};
