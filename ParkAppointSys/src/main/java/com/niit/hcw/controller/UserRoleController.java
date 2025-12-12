package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "UserRoleController-用户角色接口", description = "用户与角色关联管理")
@RequestMapping("/user-roles")
public class UserRoleController extends BaseController<UserRoleService, UserRole> {}
