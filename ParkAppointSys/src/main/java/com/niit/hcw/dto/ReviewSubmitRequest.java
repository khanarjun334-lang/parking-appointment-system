package com.niit.hcw.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.NotBlank;

@Data
public class ReviewSubmitRequest {
    @NotNull(message = "停车场ID不能为空")
    private Long lotId;

    @NotBlank(message = "订单号不能为空")
    private String orderNo;

    @NotNull(message = "评分不能为空")
    private Integer score;

    private String content;
    private String images;
    private Integer isAnonymous;
}
