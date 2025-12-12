package com.niit.hcw.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.niit.hcw.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("lot_reviews")
public class LotReview extends BaseEntity {
    private Long lotId;
    private Long userId;
    private String orderNo;
    private Integer score;
    private String content;
    private String images; // JSON
    private String reply;
    private Integer isAnonymous;
}
