package com.niit.hcw.task;

import com.niit.hcw.service.UserCouponService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 优惠券过期定时任务
 * 每小时执行一次，标记已过期的用户优惠券
 * Requirements: 7.1
 */
@Component
public class CouponExpireTask {

    private static final Logger log = LoggerFactory.getLogger(CouponExpireTask.class);

    private final UserCouponService userCouponService;

    public CouponExpireTask(UserCouponService userCouponService) {
        this.userCouponService = userCouponService;
    }

    /**
     * 每小时执行一次优惠券过期标记任务
     * cron: 秒 分 时 日 月 周
     * 0 0 * * * ? 表示每小时的第0分0秒执行
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void markExpiredCoupons() {
        log.info("开始执行优惠券过期标记任务");
        try {
            int count = userCouponService.markExpiredCoupons();
            log.info("优惠券过期标记任务执行完成，标记数量: {}", count);
        } catch (Exception e) {
            log.error("优惠券过期标记任务执行失败", e);
        }
    }
}
