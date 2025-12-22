package com.niit.hcw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.niit.hcw.dto.SettlementQueryRequest;
import com.niit.hcw.dto.SettlementSummaryVO;
import com.niit.hcw.entity.*;
import com.niit.hcw.exception.BusinessException;
import com.niit.hcw.mapper.*;
import com.niit.hcw.service.AccountService;
import com.niit.hcw.service.SettlementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 分账服务实现
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7, 6.1, 6.2, 6.3
 */
@Service
public class SettlementServiceImpl implements SettlementService {

    private static final Logger log = LoggerFactory.getLogger(SettlementServiceImpl.class);

    private final SettlementMapper settlementMapper;
    private final SettlementItemMapper settlementItemMapper;
    private final ReservationMapper reservationMapper;
    private final OperatorAccountMapper operatorAccountMapper;
    private final OperatorParkingLotMapper operatorParkingLotMapper;
    private final PlatformAccountMapper platformAccountMapper;
    private final AccountService accountService;

    /**
     * 默认分账比例：运营商获得90%
     */
    private static final BigDecimal DEFAULT_SETTLEMENT_RATIO = new BigDecimal("0.90");

    /**
     * 平台账户固定ID
     */
    private static final Long PLATFORM_ACCOUNT_ID = 1L;

    public SettlementServiceImpl(SettlementMapper settlementMapper,
                                  SettlementItemMapper settlementItemMapper,
                                  ReservationMapper reservationMapper,
                                  OperatorAccountMapper operatorAccountMapper,
                                  OperatorParkingLotMapper operatorParkingLotMapper,
                                  PlatformAccountMapper platformAccountMapper,
                                  AccountService accountService) {
        this.settlementMapper = settlementMapper;
        this.settlementItemMapper = settlementItemMapper;
        this.reservationMapper = reservationMapper;
        this.operatorAccountMapper = operatorAccountMapper;
        this.operatorParkingLotMapper = operatorParkingLotMapper;
        this.platformAccountMapper = platformAccountMapper;
        this.accountService = accountService;
    }


    /**
     * 执行每日分账
     * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7
     * Property 10: 分账计算正确性
     * Property 11: 分账幂等性
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executeDailySettlement(LocalDate settleDate) {
        log.info("开始执行分账任务，结算日期: {}", settleDate);

        // Requirements: 5.7 - THE Settlement_Service SHALL only process orders with status 'completed' that have not been settled yet
        // 查询待分账订单：status=completed, settled=0
        LocalDateTime startOfDay = settleDate.atStartOfDay();
        LocalDateTime endOfDay = settleDate.atTime(LocalTime.MAX);

        List<Reservation> pendingOrders = reservationMapper.selectList(
            new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, "completed")
                .eq(Reservation::getSettled, 0)
                .ge(Reservation::getPayTime, startOfDay)
                .le(Reservation::getPayTime, endOfDay)
        );

        if (pendingOrders.isEmpty()) {
            log.info("没有待分账订单，结算日期: {}", settleDate);
            return;
        }

        log.info("找到 {} 个待分账订单", pendingOrders.size());

        // 获取停车场与运营商的映射关系
        Set<Long> lotIds = pendingOrders.stream()
            .map(Reservation::getLotId)
            .collect(Collectors.toSet());
        
        Map<Long, Long> lotToOperatorMap = getLotToOperatorMap(lotIds);

        // 按运营商分组
        Map<Long, List<Reservation>> ordersByOperator = new HashMap<>();
        for (Reservation order : pendingOrders) {
            Long operatorId = lotToOperatorMap.get(order.getLotId());
            if (operatorId != null) {
                ordersByOperator.computeIfAbsent(operatorId, k -> new ArrayList<>()).add(order);
            } else {
                log.warn("订单 {} 的停车场 {} 没有关联运营商，跳过分账", order.getOrderNo(), order.getLotId());
            }
        }

        // Requirements: 5.2, 5.3 - 按运营商计算分账金额
        for (Map.Entry<Long, List<Reservation>> entry : ordersByOperator.entrySet()) {
            Long operatorId = entry.getKey();
            List<Reservation> orders = entry.getValue();
            
            try {
                processOperatorSettlement(operatorId, orders, settleDate);
            } catch (Exception e) {
                log.error("运营商 {} 分账失败: {}", operatorId, e.getMessage(), e);
                // Requirements: 5.6 - IF settlement fails for any operator, THEN THE Settlement_Service SHALL mark that settlement as 'failed'
                createFailedSettlement(operatorId, orders, settleDate, e.getMessage());
            }
        }

        log.info("分账任务执行完成，结算日期: {}", settleDate);
    }

    /**
     * 处理单个运营商的分账
     */
    private void processOperatorSettlement(Long operatorId, List<Reservation> orders, LocalDate settleDate) {
        // 获取运营商账户和分账比例
        OperatorAccount operatorAccount = getOrCreateOperatorAccount(operatorId);
        BigDecimal settlementRatio = operatorAccount.getSettlementRatio() != null 
            ? operatorAccount.getSettlementRatio() 
            : DEFAULT_SETTLEMENT_RATIO;

        // Requirements: 5.2, 5.3 - 计算分账金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<SettlementItem> items = new ArrayList<>();

        for (Reservation order : orders) {
            BigDecimal payAmount = order.getPayAmount() != null ? order.getPayAmount() : BigDecimal.ZERO;
            totalAmount = totalAmount.add(payAmount);

            // Property 10: 分账计算正确性
            // operator_amount = total_amount * settlement_ratio
            // platform_fee = total_amount * (1 - settlement_ratio)
            BigDecimal operatorAmount = payAmount.multiply(settlementRatio).setScale(2, RoundingMode.HALF_UP);
            BigDecimal platformFee = payAmount.subtract(operatorAmount);

            SettlementItem item = new SettlementItem();
            item.setOrderNo(order.getOrderNo());
            item.setLotId(order.getLotId());
            item.setPayAmount(payAmount);
            item.setPlatformFee(platformFee);
            item.setOperatorAmount(operatorAmount);
            items.add(item);
        }

        // 计算汇总金额
        BigDecimal totalOperatorAmount = totalAmount.multiply(settlementRatio).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPlatformFee = totalAmount.subtract(totalOperatorAmount);

        // Requirements: 5.4 - 创建分账记录
        Settlement settlement = new Settlement();
        settlement.setSettlementNo(generateSettlementNo(operatorId, settleDate));
        settlement.setOperatorId(operatorId);
        settlement.setSettleDate(settleDate);
        settlement.setOrderCount(orders.size());
        settlement.setTotalAmount(totalAmount);
        settlement.setPlatformFee(totalPlatformFee);
        settlement.setOperatorAmount(totalOperatorAmount);
        settlement.setStatus("pending");
        settlementMapper.insert(settlement);

        // 保存分账明细
        for (SettlementItem item : items) {
            item.setSettlementId(settlement.getId());
            settlementItemMapper.insert(item);
        }

        // Requirements: 5.5 - 执行资金转移
        executeSettlementTransfer(settlement, operatorAccount, orders);
    }


    /**
     * 执行分账资金转移
     * Requirements: 5.5, 5.6
     */
    private void executeSettlementTransfer(Settlement settlement, OperatorAccount operatorAccount, 
                                            List<Reservation> orders) {
        try {
            // 从平台账户扣款
            PlatformAccount platformAccount = accountService.getOrInitPlatformAccount();
            BigDecimal platformBalance = platformAccount.getBalance();
            
            if (platformBalance.compareTo(settlement.getOperatorAmount()) < 0) {
                throw new BusinessException("平台账户余额不足，无法完成分账");
            }

            // 更新平台账户余额
            BigDecimal newPlatformBalance = platformBalance.subtract(settlement.getOperatorAmount());
            LambdaUpdateWrapper<PlatformAccount> platformUpdate = new LambdaUpdateWrapper<>();
            platformUpdate.eq(PlatformAccount::getId, PLATFORM_ACCOUNT_ID)
                .set(PlatformAccount::getBalance, newPlatformBalance)
                .set(PlatformAccount::getUpdatedAt, LocalDateTime.now());
            platformAccountMapper.update(null, platformUpdate);

            // 记录平台账户出账流水
            accountService.recordTransaction(
                "platform",
                PLATFORM_ACCOUNT_ID,
                "settlement_out",
                settlement.getOperatorAmount().negate(),
                newPlatformBalance,
                null,
                settlement.getId(),
                "分账出账至运营商 " + settlement.getOperatorId()
            );

            // 向运营商账户入账
            BigDecimal newOperatorBalance = operatorAccount.getBalance().add(settlement.getOperatorAmount());
            LambdaUpdateWrapper<OperatorAccount> operatorUpdate = new LambdaUpdateWrapper<>();
            operatorUpdate.eq(OperatorAccount::getId, operatorAccount.getId())
                .set(OperatorAccount::getBalance, newOperatorBalance)
                .set(OperatorAccount::getUpdatedAt, LocalDateTime.now());
            operatorAccountMapper.update(null, operatorUpdate);

            // 记录运营商账户入账流水
            accountService.recordTransaction(
                "operator",
                operatorAccount.getId(),
                "settlement_in",
                settlement.getOperatorAmount(),
                newOperatorBalance,
                null,
                settlement.getId(),
                "分账入账，分账单号: " + settlement.getSettlementNo()
            );

            // 更新分账状态为已完成
            LambdaUpdateWrapper<Settlement> settlementUpdate = new LambdaUpdateWrapper<>();
            settlementUpdate.eq(Settlement::getId, settlement.getId())
                .set(Settlement::getStatus, "completed")
                .set(Settlement::getCompletedAt, LocalDateTime.now());
            settlementMapper.update(null, settlementUpdate);

            // Property 11: 分账幂等性 - 更新订单 settled 标记
            // Requirements: 5.7 - 确保订单只被分账一次
            for (Reservation order : orders) {
                LambdaUpdateWrapper<Reservation> orderUpdate = new LambdaUpdateWrapper<>();
                orderUpdate.eq(Reservation::getId, order.getId())
                    .eq(Reservation::getSettled, 0) // 乐观锁，确保幂等性
                    .set(Reservation::getSettled, 1)
                    .set(Reservation::getSettlementId, settlement.getId());
                reservationMapper.update(null, orderUpdate);
            }

            log.info("运营商 {} 分账成功，分账单号: {}, 金额: {}", 
                settlement.getOperatorId(), settlement.getSettlementNo(), settlement.getOperatorAmount());

        } catch (Exception e) {
            // Requirements: 5.6 - 分账失败处理
            LambdaUpdateWrapper<Settlement> failUpdate = new LambdaUpdateWrapper<>();
            failUpdate.eq(Settlement::getId, settlement.getId())
                .set(Settlement::getStatus, "failed")
                .set(Settlement::getFailReason, e.getMessage());
            settlementMapper.update(null, failUpdate);
            throw e;
        }
    }

    /**
     * 创建失败的分账记录
     */
    private void createFailedSettlement(Long operatorId, List<Reservation> orders, 
                                         LocalDate settleDate, String failReason) {
        BigDecimal totalAmount = orders.stream()
            .map(o -> o.getPayAmount() != null ? o.getPayAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        OperatorAccount operatorAccount = getOrCreateOperatorAccount(operatorId);
        BigDecimal settlementRatio = operatorAccount.getSettlementRatio() != null 
            ? operatorAccount.getSettlementRatio() 
            : DEFAULT_SETTLEMENT_RATIO;

        BigDecimal operatorAmount = totalAmount.multiply(settlementRatio).setScale(2, RoundingMode.HALF_UP);
        BigDecimal platformFee = totalAmount.subtract(operatorAmount);

        Settlement settlement = new Settlement();
        settlement.setSettlementNo(generateSettlementNo(operatorId, settleDate));
        settlement.setOperatorId(operatorId);
        settlement.setSettleDate(settleDate);
        settlement.setOrderCount(orders.size());
        settlement.setTotalAmount(totalAmount);
        settlement.setPlatformFee(platformFee);
        settlement.setOperatorAmount(operatorAmount);
        settlement.setStatus("failed");
        settlement.setFailReason(failReason);
        settlementMapper.insert(settlement);
    }

    /**
     * 获取或创建运营商账户
     */
    private OperatorAccount getOrCreateOperatorAccount(Long operatorId) {
        OperatorAccount account = operatorAccountMapper.selectOne(
            new LambdaQueryWrapper<OperatorAccount>()
                .eq(OperatorAccount::getOperatorId, operatorId)
        );

        if (account == null) {
            account = new OperatorAccount();
            account.setOperatorId(operatorId);
            account.setBalance(BigDecimal.ZERO);
            account.setFrozenAmount(BigDecimal.ZERO);
            account.setSettlementRatio(DEFAULT_SETTLEMENT_RATIO);
            account.setUpdatedAt(LocalDateTime.now());
            operatorAccountMapper.insert(account);
        }

        return account;
    }

    /**
     * 获取停车场到运营商的映射
     */
    private Map<Long, Long> getLotToOperatorMap(Set<Long> lotIds) {
        if (lotIds.isEmpty()) {
            return Collections.emptyMap();
        }

        List<OperatorParkingLot> relations = operatorParkingLotMapper.selectList(
            new LambdaQueryWrapper<OperatorParkingLot>()
                .in(OperatorParkingLot::getLotId, lotIds)
        );

        return relations.stream()
            .collect(Collectors.toMap(
                OperatorParkingLot::getLotId,
                OperatorParkingLot::getOperatorId,
                (existing, replacement) -> existing
            ));
    }

    /**
     * 生成分账单号
     */
    private String generateSettlementNo(Long operatorId, LocalDate settleDate) {
        return String.format("STL%s%06d%04d",
            settleDate.toString().replace("-", ""),
            operatorId % 1000000,
            (int) (Math.random() * 10000));
    }


    /**
     * 查询分账记录（管理员）
     * Requirements: 6.1
     */
    @Override
    public IPage<Settlement> querySettlements(SettlementQueryRequest req) {
        Page<Settlement> page = new Page<>(req.getCurrent(), req.getSize());
        
        LambdaQueryWrapper<Settlement> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按运营商过滤
        if (req.getOperatorId() != null) {
            queryWrapper.eq(Settlement::getOperatorId, req.getOperatorId());
        }
        
        // 按日期范围过滤
        if (req.getStartDate() != null) {
            queryWrapper.ge(Settlement::getSettleDate, req.getStartDate());
        }
        if (req.getEndDate() != null) {
            queryWrapper.le(Settlement::getSettleDate, req.getEndDate());
        }
        
        // 按状态过滤
        if (req.getStatus() != null && !req.getStatus().isEmpty()) {
            queryWrapper.eq(Settlement::getStatus, req.getStatus());
        }
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(Settlement::getCreatedAt);
        
        return settlementMapper.selectPage(page, queryWrapper);
    }

    /**
     * 查询分账记录（运营商）
     * Requirements: 6.2
     * Property 12: 分账权限隔离
     */
    @Override
    public IPage<Settlement> queryOperatorSettlements(Long operatorId, SettlementQueryRequest req) {
        if (operatorId == null) {
            throw new BusinessException("运营商ID不能为空");
        }
        
        // Property 12: 分账权限隔离 - 强制设置运营商ID，确保只能查询自己的分账记录
        req.setOperatorId(operatorId);
        return querySettlements(req);
    }

    /**
     * 获取分账汇总
     * Requirements: 6.3
     */
    @Override
    public SettlementSummaryVO getSettlementSummary(Long operatorId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<Settlement> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按运营商过滤
        if (operatorId != null) {
            queryWrapper.eq(Settlement::getOperatorId, operatorId);
        }
        
        // 按日期范围过滤
        if (startDate != null) {
            queryWrapper.ge(Settlement::getSettleDate, startDate);
        }
        if (endDate != null) {
            queryWrapper.le(Settlement::getSettleDate, endDate);
        }
        
        // 只统计已完成的分账
        queryWrapper.eq(Settlement::getStatus, "completed");
        
        List<Settlement> settlements = settlementMapper.selectList(queryWrapper);
        
        SettlementSummaryVO summary = new SettlementSummaryVO();
        
        if (settlements.isEmpty()) {
            summary.setTotalAmount(BigDecimal.ZERO);
            summary.setTotalPlatformFee(BigDecimal.ZERO);
            summary.setTotalOperatorAmount(BigDecimal.ZERO);
            summary.setOrderCount(0);
            summary.setSettlementCount(0);
        } else {
            BigDecimal totalAmount = BigDecimal.ZERO;
            BigDecimal totalPlatformFee = BigDecimal.ZERO;
            BigDecimal totalOperatorAmount = BigDecimal.ZERO;
            int orderCount = 0;
            
            for (Settlement s : settlements) {
                totalAmount = totalAmount.add(s.getTotalAmount() != null ? s.getTotalAmount() : BigDecimal.ZERO);
                totalPlatformFee = totalPlatformFee.add(s.getPlatformFee() != null ? s.getPlatformFee() : BigDecimal.ZERO);
                totalOperatorAmount = totalOperatorAmount.add(s.getOperatorAmount() != null ? s.getOperatorAmount() : BigDecimal.ZERO);
                orderCount += s.getOrderCount() != null ? s.getOrderCount() : 0;
            }
            
            summary.setTotalAmount(totalAmount);
            summary.setTotalPlatformFee(totalPlatformFee);
            summary.setTotalOperatorAmount(totalOperatorAmount);
            summary.setOrderCount(orderCount);
            summary.setSettlementCount(settlements.size());
        }
        
        return summary;
    }
}
