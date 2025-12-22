package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hcw.dto.UserCouponVO;
import com.niit.hcw.entity.*;
import com.niit.hcw.mapper.*;
import com.niit.hcw.service.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.exception.BusinessException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户优惠券服务实现
 * 
 * Requirements: 2.2, 2.3, 2.4, 2.5, 2.6 - 用户领取优惠券
 * Requirements: 3.2, 3.3, 3.4, 3.5, 3.6, 3.7 - 用户使用优惠券
 * Requirements: 7.1, 7.3 - 优惠券过期处理
 */
@Service
public class UserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> implements UserCouponService {
    
    private final CouponMapper couponMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * Redis锁前缀，用于防止优惠券超领
     */
    private static final String COUPON_CLAIM_LOCK_PREFIX = "coupon:claim:lock:";
    
    /**
     * Redis锁前缀，用于防止优惠券重复使用
     */
    private static final String COUPON_USE_LOCK_PREFIX = "coupon:use:lock:";
    
    /**
     * Redis锁过期时间（秒）
     */
    private static final long LOCK_EXPIRE_SECONDS = 10;

    public UserCouponServiceImpl(CouponMapper couponMapper, RedisTemplate<String, Object> redisTemplate) {
        this.couponMapper = couponMapper;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 领取优惠券
     * 
     * 增强功能：
     * 1. 库存校验（total_count vs claimed_count）
     * 2. 使用 Redis 分布式锁防止超领
     * 3. 原子递增 claimed_count
     * 
     * Requirements: 2.2, 2.3, 2.4, 2.5, 2.6
     * 
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 用户优惠券记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserCoupon claim(Long userId, Long couponId) {
        // 1. 校验优惠券是否存在
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new BusinessException(ResultCode.FAILED, "优惠券不存在");
        }
        
        // 2. 校验优惠券有效期
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            throw new BusinessException(ResultCode.FAILED, "优惠券未开始");
        }
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            throw new BusinessException(ResultCode.FAILED, "优惠券已过期");
        }
        
        // 3. 使用 Redis 分布式锁防止并发领取
        String lockKey = COUPON_CLAIM_LOCK_PREFIX + userId + ":" + couponId;
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", LOCK_EXPIRE_SECONDS, TimeUnit.SECONDS);
        
        if (locked == null || !locked) {
            throw new BusinessException(ResultCode.FAILED, "操作太频繁，请稍后再试");
        }
        
        try {
            // 4. 校验是否已领取过（幂等性检查）
            // Requirements: 2.3, 2.4 - 重复领取校验
            long count = this.count(new LambdaQueryWrapper<UserCoupon>()
                    .eq(UserCoupon::getUserId, userId)
                    .eq(UserCoupon::getCouponId, couponId));
            if (count > 0) {
                throw new BusinessException(ResultCode.FAILED, "已领取过该优惠券");
            }
            
            // 5. 原子递增 claimed_count，同时校验库存
            // Requirements: 2.2, 2.6 - 库存校验和原子递增
            int updated = couponMapper.incrementClaimedCount(couponId);
            if (updated == 0) {
                throw new BusinessException(ResultCode.FAILED, "优惠券已领完");
            }
            
            // 6. 创建用户优惠券记录
            // Requirements: 2.5 - 创建 user_coupon 记录
            UserCoupon uc = new UserCoupon();
            uc.setUserId(userId);
            uc.setCouponId(couponId);
            uc.setStatus("unused");
            this.save(uc);
            
            return uc;
        } finally {
            // 释放锁
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    public List<UserCoupon> my(Long userId) {
        return this.list(new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getUserId, userId));
    }
    
    /**
     * 获取用户优惠券详细列表（包含优惠券模板信息）
     */
    @Override
    public List<UserCouponVO> myDetail(Long userId) {
        // 查询用户所有优惠券
        List<UserCoupon> userCoupons = this.list(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .orderByDesc(UserCoupon::getCreatedAt)
        );
        
        if (userCoupons.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        // 获取优惠券详情
        List<Long> couponIds = userCoupons.stream()
            .map(UserCoupon::getCouponId)
            .collect(java.util.stream.Collectors.toList());
        List<Coupon> coupons = couponMapper.selectBatchIds(couponIds);
        
        // 构建优惠券ID到优惠券的映射
        java.util.Map<Long, Coupon> couponMap = coupons.stream()
            .collect(java.util.stream.Collectors.toMap(Coupon::getId, c -> c));
        
        // 构建VO列表
        List<UserCouponVO> result = new java.util.ArrayList<>();
        for (UserCoupon uc : userCoupons) {
            Coupon coupon = couponMap.get(uc.getCouponId());
            if (coupon == null) {
                continue;
            }
            
            UserCouponVO vo = new UserCouponVO();
            vo.setId(uc.getId());
            vo.setCouponId(coupon.getId());
            vo.setName(coupon.getName());
            vo.setType(coupon.getType());
            vo.setValue(coupon.getValue());
            vo.setMinSpend(coupon.getMinSpend());
            vo.setStartTime(coupon.getStartTime());
            vo.setEndTime(coupon.getEndTime());
            vo.setStatus(uc.getStatus());
            vo.setScope(coupon.getScope());
            vo.setOperatorId(coupon.getOperatorId());
            // 暂不查询运营商名称，可以后续优化
            vo.setOperatorName(null);
            vo.setApplicable(null);
            vo.setNotApplicableReason(null);
            
            result.add(vo);
        }
        
        return result;
    }
    
    /**
     * 使用优惠券
     * 
     * 功能：
     * 1. 校验有效期（start_time <= now <= end_time）
     * 2. 校验最低消费（total_amount >= min_spend）
     * 3. 校验状态（status = 'unused'）
     * 4. 计算折扣金额
     * 5. 更新 user_coupon 状态为 'used'
     * 
     * Requirements: 3.2, 3.3, 3.4, 3.5, 3.6, 3.7
     * 
     * @param userId 用户ID
     * @param userCouponId 用户优惠券ID
     * @param orderAmount 订单金额
     * @param orderNo 订单号
     * @return 折扣金额
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal useCoupon(Long userId, Long userCouponId, BigDecimal orderAmount, String orderNo) {
        // 1. 校验用户优惠券是否存在
        UserCoupon userCoupon = this.getById(userCouponId);
        if (userCoupon == null) {
            throw new BusinessException(ResultCode.FAILED, "优惠券不存在");
        }
        
        // 2. 校验优惠券归属
        if (!userCoupon.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FAILED, "优惠券不属于当前用户");
        }
        
        // 3. 校验优惠券状态
        // Requirements: 3.7 - 优惠券只能使用一次
        if (!"unused".equals(userCoupon.getStatus())) {
            throw new BusinessException(ResultCode.FAILED, "优惠券已使用或已过期");
        }
        
        // 4. 获取优惠券模板信息
        Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
        if (coupon == null) {
            throw new BusinessException(ResultCode.FAILED, "优惠券模板不存在");
        }
        
        // 5. 校验有效期
        // Requirements: 3.2 - 校验有效期
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
            throw new BusinessException(ResultCode.FAILED, "优惠券未开始");
        }
        if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
            throw new BusinessException(ResultCode.FAILED, "优惠券已过期");
        }
        
        // 6. 校验最低消费
        // Requirements: 3.3 - 校验最低消费
        if (coupon.getMinSpend() != null && orderAmount.compareTo(coupon.getMinSpend()) < 0) {
            throw new BusinessException(ResultCode.FAILED, "不满足最低消费要求");
        }
        
        // 7. 使用 Redis 分布式锁防止并发使用
        String lockKey = COUPON_USE_LOCK_PREFIX + userCouponId;
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", LOCK_EXPIRE_SECONDS, TimeUnit.SECONDS);
        
        if (locked == null || !locked) {
            throw new BusinessException(ResultCode.FAILED, "操作太频繁，请稍后再试");
        }
        
        try {
            // 8. 再次校验状态（双重检查）
            userCoupon = this.getById(userCouponId);
            if (!"unused".equals(userCoupon.getStatus())) {
                throw new BusinessException(ResultCode.FAILED, "优惠券已使用或已过期");
            }
            
            // 9. 计算折扣金额
            // Requirements: 3.4, 3.5 - 折扣计算
            BigDecimal discount = calculateDiscount(coupon.getType(), coupon.getValue(), orderAmount);
            
            // 10. 更新用户优惠券状态
            // Requirements: 3.6 - 更新状态为 'used'
            userCoupon.setStatus("used");
            userCoupon.setUsedAt(now);
            userCoupon.setOrderNo(orderNo);
            this.updateById(userCoupon);
            
            return discount;
        } finally {
            // 释放锁
            redisTemplate.delete(lockKey);
        }
    }
    
    /**
     * 计算折扣金额
     * 
     * Requirements: 3.4, 3.5
     * - amount 类型：折扣 = min(coupon.value, orderAmount)
     * - percent 类型：折扣 = orderAmount * (coupon.value / 100)
     * 
     * @param type 优惠券类型
     * @param value 优惠券面值/折扣率
     * @param orderAmount 订单金额
     * @return 折扣金额
     */
    public BigDecimal calculateDiscount(String type, BigDecimal value, BigDecimal orderAmount) {
        if ("amount".equals(type)) {
            // 金额券：折扣 = min(面值, 订单金额)
            return value.min(orderAmount);
        } else if ("percent".equals(type)) {
            // 折扣券：折扣 = 订单金额 * (折扣率 / 100)
            // 注意：value 表示折扣百分比，如 10 表示打9折，折扣金额 = orderAmount * 10%
            return orderAmount.multiply(value)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }
    
    /**
     * 标记过期优惠券
     * 
     * 将所有已过期但状态仍为 'unused' 的用户优惠券标记为 'expired'
     * 
     * Requirements: 7.1, 7.3
     * 
     * @return 标记的数量
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int markExpiredCoupons() {
        LocalDateTime now = LocalDateTime.now();
        
        // 查询所有未使用的用户优惠券，关联优惠券模板检查过期时间
        // 使用子查询方式：更新 user_coupons 表中 status='unused' 且关联的 coupon.end_time < now 的记录
        LambdaUpdateWrapper<UserCoupon> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(UserCoupon::getStatus, "unused")
                .inSql(UserCoupon::getCouponId, 
                        "SELECT id FROM coupons WHERE end_time IS NOT NULL AND end_time < '" + now + "'")
                .set(UserCoupon::getStatus, "expired");
        
        return this.getBaseMapper().update(null, updateWrapper);
    }
}
