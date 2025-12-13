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
import org.springframework.web.bind.annotation.PathVariable;
import cn.dev33.satoken.stp.StpUtil;
import com.niit.hcw.common.Result;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;

@RestController
@Tag(name = "UserVehicleController-用户车辆接口", description = "用户登记车辆信息管理")
@RequestMapping("/user-vehicles")
public class UserVehicleController extends BaseController<UserVehicleService, UserVehicle> {
    @GetMapping("/my")
    @Operation(summary = "我的车辆列表", description = "查询当前登录用户绑定的车辆")
    public Result<java.util.List<UserVehicle>> my() {
        Long userId = StpUtil.getLoginIdAsLong();
        java.util.List<UserVehicle> list = service.list(new LambdaQueryWrapper<UserVehicle>().eq(UserVehicle::getUserId, userId));
        return Result.success(list);
    }

    @PostMapping("/{id}/set-default")
    @Operation(summary = "设置默认车辆", description = "将指定车辆设为默认")
    public Result<Boolean> setDefault(@PathVariable Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        service.update(new LambdaUpdateWrapper<UserVehicle>()
                .eq(UserVehicle::getUserId, userId)
                .set(UserVehicle::getIsDefault, 0));
        boolean ok = service.update(new LambdaUpdateWrapper<UserVehicle>()
                .eq(UserVehicle::getId, id)
                .eq(UserVehicle::getUserId, userId)
                .set(UserVehicle::getIsDefault, 1));
        return Result.success(ok);
    }
}
