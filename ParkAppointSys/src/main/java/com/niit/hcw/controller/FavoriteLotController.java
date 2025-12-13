package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import cn.dev33.satoken.stp.StpUtil;
import com.niit.hcw.common.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;

@RestController
@Tag(name = "FavoriteLotController-收藏停车场接口", description = "用户收藏的停车场管理")
@RequestMapping("/favorite-lots")
public class FavoriteLotController extends BaseController<FavoriteLotService, FavoriteLot> {
    @GetMapping("/my")
    @Operation(summary = "我的收藏停车场", description = "查询当前登录用户的收藏")
    public Result<java.util.List<FavoriteLot>> my() {
        Long userId = StpUtil.getLoginIdAsLong();
        java.util.List<FavoriteLot> list = service.list(new LambdaQueryWrapper<FavoriteLot>().eq(FavoriteLot::getUserId, userId));
        return Result.success(list);
    }

    @PostMapping("/add")
    @Operation(summary = "收藏停车场", description = "添加收藏")
    public Result<Boolean> add(@RequestParam Long lotId) {
        Long userId = StpUtil.getLoginIdAsLong();
        long count = service.count(new LambdaQueryWrapper<FavoriteLot>().eq(FavoriteLot::getUserId, userId).eq(FavoriteLot::getLotId, lotId));
        if (count == 0) {
            FavoriteLot fav = new FavoriteLot();
            fav.setUserId(userId);
            fav.setLotId(lotId);
            return Result.success(service.save(fav));
        }
        return Result.success(true);
    }

    @DeleteMapping("/{lotId}")
    @Operation(summary = "取消收藏", description = "删除收藏")
    public Result<Boolean> removeMy(@PathVariable Long lotId) {
        Long userId = StpUtil.getLoginIdAsLong();
        boolean ok = service.remove(new LambdaQueryWrapper<FavoriteLot>().eq(FavoriteLot::getUserId, userId).eq(FavoriteLot::getLotId, lotId));
        return Result.success(ok);
    }
}
