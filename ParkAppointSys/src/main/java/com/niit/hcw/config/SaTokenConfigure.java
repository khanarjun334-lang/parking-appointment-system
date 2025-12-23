package com.niit.hcw.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.context.SaHolder;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.beans.factory.annotation.Autowired;
import com.niit.hcw.service.PermissionService;
import com.niit.hcw.entity.Permission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {
    @Autowired
    private PermissionService permissionService;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handler -> {
            String method = SaHolder.getRequest().getMethod();
            if ("OPTIONS".equalsIgnoreCase(method)) {
                return;
            }
            SaRouter.match("/**")
                    .notMatch(
                        "/users/login", 
                        "/users/login/**", 
                        "/users/register", 
                        "/users/send-code", 
                        "/payments/alipay/sandbox/notify",
                        "/payments/alipay/sandbox/return",
                        "/payments/alipay/sandbox/redirect",
                        // Swagger/OpenAPI 相关路径
                        "/doc.html", 
                        "/swagger-ui.html",
                        "/swagger-ui/**", 
                        "/swagger-resources/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                        "/webjars/**",
                        "/static/**",
                        "/favicon.ico"
                    )
                    .check(r -> {
                        StpUtil.checkLogin();
                        String reqPath = SaHolder.getRequest().getRequestPath();
                        java.util.List<String> candidates = new java.util.ArrayList<>();
                        candidates.add(reqPath);
                        String[] parts = reqPath.split("/");
                        for (int i = parts.length; i > 0; i--) {
                            String seg = parts[i - 1];
                            if (seg.matches("^[0-9]+$")) {
                                String prefix = String.join("/", java.util.Arrays.copyOf(parts, i - 1));
                                if (!prefix.isEmpty()) {
                                    candidates.add(prefix.startsWith("/") ? prefix : "/" + prefix);
                                }
                            }
                        }
                        java.util.List<Permission> matched = permissionService.list(new LambdaQueryWrapper<Permission>()
                                .in(Permission::getCode, candidates));
                        if (matched != null && !matched.isEmpty()) {
                            Permission target = matched.stream().max(java.util.Comparator.comparingInt(p -> p.getCode() != null ? p.getCode().length() : 0)).orElse(null);
                            if (target != null && target.getCode() != null) {
                                StpUtil.checkPermission(target.getCode());
                            }
                        }
                    });
        })).addPathPatterns("/**");
    }
}
