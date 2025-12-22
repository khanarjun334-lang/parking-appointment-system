package com.niit.hcw.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.niit.hcw.dto.SettlementQueryRequest;
import com.niit.hcw.dto.SettlementSummaryVO;
import com.niit.hcw.entity.Settlement;

import java.time.LocalDate;

/**
 * 分账服务接口
 * 负责每日自动分账、分账记录查询等功能
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7, 6.1, 6.2, 6.3
 */
public interface SettlementService {

    /**
     * 执行每日分账
     * 查询待分账订单（status=completed, settled=0），按运营商分组计算分账金额，
     * 创建分账记录和明细，从平台账户扣款，向运营商账户入账
     * 
     * @param settleDate 结算日期（通常为前一天）
     * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7
     */
    void executeDailySettlement(LocalDate settleDate);

    /**
     * 查询分账记录（管理员）
     * 返回所有分账记录，支持按日期范围、运营商、状态过滤
     * 
     * @param req 查询请求
     * @return 分页结果
     * Requirements: 6.1
     */
    IPage<Settlement> querySettlements(SettlementQueryRequest req);

    /**
     * 查询分账记录（运营商）
     * 仅返回指定运营商的分账记录
     * 
     * @param operatorId 运营商ID
     * @param req 查询请求
     * @return 分页结果
     * Requirements: 6.2
     */
    IPage<Settlement> queryOperatorSettlements(Long operatorId, SettlementQueryRequest req);

    /**
     * 获取分账汇总
     * 统计指定时间范围内的分账总金额、平台服务费、运营商所得等
     * 
     * @param operatorId 运营商ID（可选，为null时统计所有）
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分账汇总
     * Requirements: 6.3
     */
    SettlementSummaryVO getSettlementSummary(Long operatorId, LocalDate startDate, LocalDate endDate);
}
