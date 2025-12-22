package com.niit.hcw.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 分账查询请求
 * Requirements: 6.1, 6.2, 6.3 - 分账记录与查询
 */
@Data
public class SettlementQueryRequest {
    
    /**
     * 运营商ID（管理员查询时可指定，运营商查询时自动填充）
     */
    private Long operatorId;
    
    /**
     * 开始日期
     */
    private LocalDate startDate;
    
    /**
     * 结束日期
     */
    private LocalDate endDate;
    
    /**
     * 状态：pending(待处理) / completed(已完成) / failed(失败)
     */
    private String status;
    
    /**
     * 当前页码，默认1
     */
    private Integer current = 1;
    
    /**
     * 每页大小，默认10
     */
    private Integer size = 10;
}
