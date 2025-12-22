package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 运营商账户实体
 * 每个运营商一个账户，用于接收分账资金
 * Requirements: 4.2, 5.5
 */
@Data
@TableName("operator_account")
public class OperatorAccount implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 运营商ID
     */
    private Long operatorId;

    /**
     * 账户余额
     */
    private BigDecimal balance;

    /**
     * 冻结金额
     */
    private BigDecimal frozenAmount;

    /**
     * 分账比例（运营商所得），默认0.90表示运营商获得90%
     */
    private BigDecimal settlementRatio;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
