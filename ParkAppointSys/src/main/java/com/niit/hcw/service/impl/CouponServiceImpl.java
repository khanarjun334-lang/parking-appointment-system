package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.dto.UserCouponVO;
import com.niit.hcw.entity.*;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.mapper.*;
import com.niit.hcw.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {
    
    @Autowired
    private ParkingLotService parkingLotService;
    
    @Autowired
    private OperatorService operatorService;
    
    @Autowired
    private UserCouponMapper userCouponMapper;
    
    /**
     * 创建优惠券（区分平台级和运营商级）
     * 
     * Requirements: 1.1, 1.2, 1.3
     * Property 1: 优惠券作用域正确性
     * Property 2: 运营商优惠券权限隔离
     */
    @Override
    public Coupon createCoupon(Long operatorId, Coupon coupon) {
        if (operatorId == null) {
            // 平台管理员创建平台级优惠券
            // Requirements: 1.1 - WHEN a Platform_Admin creates a coupon, THE Coupon_Service SHALL mark it as platform-level
            coupon.setScope("platform");
            coupon.setOperatorId(null);
        } else {
            // 运营商创建运营商级优惠券
            // Requirements: 1.2 - WHEN an Operator creates a coupon, THE Coupon_Service SHALL associate it with the operator's parking lots only
            
            // Requirements: 1.3 - THE Coupon_Service SHALL validate that Operators can only create coupons for their own parking lots
            // 如果优惠券已设置了operatorId，校验是否与当前运营商匹配
            if (coupon.getOperatorId() != null && !coupon.getOperatorId().equals(operatorId)) {
                throw new BusinessException(ResultCode.COUPON_PERMISSION_DENIED, "运营商只能创建自己的优惠券");
            }
            
            coupon.setScope("operator");
            coupon.setOperatorId(operatorId);
        }
        
        // 初始化已领取数量
        if (coupon.getClaimedCount() == null) {
            coupon.setClaimedCount(0);
        }
        
        // 默认状态为启用
        if (coupon.getStatus() == null) {
            coupon.setStatus(1);
        }
        
        this.save(coupon);
        return coupon;
    }
    
    /**
     * 获取用户可领取的优惠券列表
     * 
     * Requirements: 1.4, 2.1
     * Property 3: 可领取优惠券过滤正确性
     */
    @Override
    public List<Coupon> getClaimableCoupons(Long userId, Long lotId) {
        LocalDateTime now = LocalDateTime.now();
        
        // 查询用户已领取的优惠券ID列表
        List<Long> claimedCouponIds = userCouponMapper.selectList(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .select(UserCoupon::getCouponId)
        ).stream().map(UserCoupon::getCouponId).collect(Collectors.toList());
        
        // 构建查询条件：有效期内、状态启用、有库存
        LambdaQueryWrapper<Coupon> queryWrapper = new LambdaQueryWrapper<Coupon>()
            .eq(Coupon::getStatus, 1)
            .le(Coupon::getStartTime, now)
            .ge(Coupon::getEndTime, now)
            .and(w -> w
                .eq(Coupon::getTotalCount, -1) // 无限量
                .or()
                .apply("total_count > claimed_count") // 有库存
            );
        
        // 排除已领取的优惠券
        if (!claimedCouponIds.isEmpty()) {
            queryWrapper.notIn(Coupon::getId, claimedCouponIds);
        }
        
        // Requirements: 1.4 - WHEN displaying available coupons to a User, THE Coupon_Service SHALL show both platform-level coupons and operator-level coupons applicable to the selected parking lot
        if (lotId != null) {
            // 获取停车场对应的运营商ID
            ParkingLot parkingLot = parkingLotService.getById(lotId);
            if (parkingLot != null && parkingLot.getOperatorId() != null) {
                Long operatorId = parkingLot.getOperatorId();
                // 平台级优惠券 + 该运营商的优惠券
                queryWrapper.and(w -> w
                    .eq(Coupon::getScope, "platform")
                    .or()
                    .and(inner -> inner
                        .eq(Coupon::getScope, "operator")
                        .eq(Coupon::getOperatorId, operatorId)
                    )
                );
            } else {
                // 停车场不存在或无运营商，只返回平台级优惠券
                queryWrapper.eq(Coupon::getScope, "platform");
            }
        } else {
            // 未指定停车场，返回所有可领取的优惠券（平台级 + 所有运营商级）
            // 用户可以在优惠券列表页面看到所有可领取的优惠券
            // 不做 scope 过滤
        }
        
        return this.list(queryWrapper);
    }
    
    /**
     * 获取用户可用于指定停车场的优惠券
     * 
     * Requirements: 3.1, 3.2, 3.3
     * Property 6: 优惠券使用条件校验
     */
    @Override
    public List<UserCouponVO> getApplicableCoupons(Long userId, Long lotId, BigDecimal orderAmount) {
        LocalDateTime now = LocalDateTime.now();
        
        // 获取停车场信息
        ParkingLot parkingLot = parkingLotService.getById(lotId);
        Long operatorId = parkingLot != null ? parkingLot.getOperatorId() : null;
        
        // 查询用户所有未使用的优惠券
        List<UserCoupon> userCoupons = userCouponMapper.selectList(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, "unused")
        );
        
        if (userCoupons.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取优惠券详情
        List<Long> couponIds = userCoupons.stream()
            .map(UserCoupon::getCouponId)
            .collect(Collectors.toList());
        List<Coupon> coupons = this.listByIds(couponIds);
        
        // 获取运营商名称映射
        List<Long> operatorIds = coupons.stream()
            .filter(c -> c.getOperatorId() != null)
            .map(Coupon::getOperatorId)
            .distinct()
            .collect(Collectors.toList());
        java.util.Map<Long, String> operatorNameMap = new java.util.HashMap<>();
        if (!operatorIds.isEmpty()) {
            operatorService.listByIds(operatorIds).forEach(op -> 
                operatorNameMap.put(op.getId(), op.getName())
            );
        }
        
        // 构建优惠券VO列表
        List<UserCouponVO> result = new ArrayList<>();
        for (UserCoupon uc : userCoupons) {
            Coupon coupon = coupons.stream()
                .filter(c -> c.getId().equals(uc.getCouponId()))
                .findFirst()
                .orElse(null);
            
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
            vo.setOperatorName(coupon.getOperatorId() != null ? 
                operatorNameMap.get(coupon.getOperatorId()) : null);
            
            // 校验是否可用
            boolean applicable = true;
            String notApplicableReason = null;
            
            // Requirements: 3.2 - WHEN a User selects a coupon for payment, THE Coupon_Service SHALL validate the coupon is within validity period
            if (coupon.getStartTime() != null && now.isBefore(coupon.getStartTime())) {
                applicable = false;
                notApplicableReason = "优惠券未开始";
            } else if (coupon.getEndTime() != null && now.isAfter(coupon.getEndTime())) {
                applicable = false;
                notApplicableReason = "优惠券已过期";
            }
            // Requirements: 3.3 - WHEN a User selects a coupon for payment, THE Coupon_Service SHALL validate the order amount meets minimum spend requirement
            else if (coupon.getMinSpend() != null && orderAmount.compareTo(coupon.getMinSpend()) < 0) {
                applicable = false;
                notApplicableReason = "不满足最低消费 ¥" + coupon.getMinSpend();
            }
            // Requirements: 3.1 - THE Coupon_Service SHALL return applicable unused coupons (platform-level OR operator-level matching the lot's operator)
            else if ("operator".equals(coupon.getScope())) {
                if (operatorId == null || !operatorId.equals(coupon.getOperatorId())) {
                    applicable = false;
                    notApplicableReason = "优惠券不适用于该停车场";
                }
            }
            
            vo.setApplicable(applicable);
            vo.setNotApplicableReason(notApplicableReason);
            
            result.add(vo);
        }
        
        // 将可用的优惠券排在前面
        result.sort((a, b) -> {
            if (a.getApplicable() && !b.getApplicable()) return -1;
            if (!a.getApplicable() && b.getApplicable()) return 1;
            return 0;
        });
        
        return result;
    }
}
