package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "FavoriteLotController-收藏停车场接口", description = "用户收藏的停车场管理")
@RequestMapping("/favorite-lots")
public class FavoriteLotController extends BaseController<FavoriteLotService, FavoriteLot> {}
