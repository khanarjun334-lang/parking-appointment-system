package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.validation.annotation.Validated;
import cn.dev33.satoken.stp.StpUtil;
import com.niit.hcw.common.Result;
import com.niit.hcw.dto.ReviewSubmitRequest;

@RestController
@Tag(name = "LotReviewController-评价接口", description = "停车场评价与评分管理")
@RequestMapping("/lot-reviews")
public class LotReviewController extends BaseController<LotReviewService, LotReview> {
    @PostMapping("/submit")
    @Operation(summary = "提交评价", description = "校验订单完成后提交评分与内容")
    public Result<LotReview> submit(@RequestBody @Validated ReviewSubmitRequest req) {
        Long userId = StpUtil.getLoginIdAsLong();
        LotReview review = service.submit(userId, req);
        return Result.success(review);
    }
}
