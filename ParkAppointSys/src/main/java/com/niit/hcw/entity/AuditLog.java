package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("audit_logs")
public class AuditLog extends BaseEntity {
    private Long operatorId;
    private String operatorType; // user, admin, system
    private String action;
    private String target;
    private String ipAddress;
    private String details; // JSON
}
