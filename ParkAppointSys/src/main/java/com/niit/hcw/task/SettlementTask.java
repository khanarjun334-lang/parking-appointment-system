package com.niit.hcw.task;

import com.niit.hcw.service.SettlementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 分账定时任务
 * 每日 00:30 执行，处理前一天的已完成订单分账
 * Requirements: 5.1
 */
@Component
public class SettlementTask {

    private static final Logger log = LoggerFactory.getLogger(SettlementTask.class);

    private final SettlementService settlementService;

    public SettlementTask(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    /**
     * 每日 00:30 执行分账任务
     * cron: 秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 30 0 * * ?")
    public void executeDailySettlement() {
        LocalDate settleDate = LocalDate.now().minusDays(1);
        log.info("开始执行每日分账任务，结算日期: {}", settleDate);
        try {
            settlementService.executeDailySettlement(settleDate);
            log.info("每日分账任务执行完成，结算日期: {}", settleDate);
        } catch (Exception e) {
            log.error("每日分账任务执行失败，结算日期: {}", settleDate, e);
        }
    }
}
