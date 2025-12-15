package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("roles")
public class Role extends BaseEntity {
    private String code;
    private String name;
    private String description;
    
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private java.util.List<String> permissionGroups;
}
