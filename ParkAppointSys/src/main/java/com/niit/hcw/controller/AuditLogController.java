package com.niit.hcw.controller;

import com.niit.hcw.common.BaseController;
import com.niit.hcw.entity.*;
import com.niit.hcw.service.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "AuditLogController-审计日志接口", description = "审计日志记录管理")
@RequestMapping("/audit-logs")
public class AuditLogController extends BaseController<AuditLogService, AuditLog> {}
