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
 * 平台账户实体
 * 用于存储平台统一收款的资金，所有用户支付的资金首先进入此账户
 * Requirements: 4.1, 4.2
 */
@Data
@TableName("platform_account")
public class PlatformAccount implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 平台账户余额
     */
    private BigDecimal balance;

    /**
     * 冻结金额（待分账）
     */
    private BigDecimal frozenAmount;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
