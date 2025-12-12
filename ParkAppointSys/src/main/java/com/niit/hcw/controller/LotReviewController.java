package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "LotReviewController-评价接口", description = "停车场评价与评分管理")
@RequestMapping("/lot-reviews")
public class LotReviewController extends BaseController<LotReviewService, LotReview> {}
