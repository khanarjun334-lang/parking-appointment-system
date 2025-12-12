package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "RolePermissionController-角色权限接口", description = "角色与权限关联管理")
@RequestMapping("/role-permissions")
public class RolePermissionController extends BaseController<RolePermissionService, RolePermission> {}
