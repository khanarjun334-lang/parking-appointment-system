package com.niit.hcw.config;

import com.niit.hcw.common.Result;
import com.niit.hcw.common.ResultCode;
import com.niit.hcw.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;
import java.util.Set;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        if (e.getResultCode() != null) {
            return Result.failed(e.getResultCode(), e.getMessage());
        }
        return Result.failed(e.getMessage());
    }

    @ExceptionHandler(NotLoginException.class)
    public Result<String> handleNotLoginException(NotLoginException e) {
        String msg;
        switch (e.getType()) {
            case NotLoginException.NOT_TOKEN:
                msg = "请求未携带token";
                break;
            case NotLoginException.INVALID_TOKEN:
                msg = "token无效";
                break;
            case NotLoginException.TOKEN_TIMEOUT:
                msg = "token已过期";
                break;
            case NotLoginException.BE_REPLACED:
                msg = "token已被顶替下线";
                break;
            case NotLoginException.KICK_OUT:
                msg = "token已被踢下线";
                break;
            default:
                msg = ResultCode.UNAUTHORIZED.getMessage();
        }
        log.warn("未登录/Token异常: {}", msg);
        return Result.failed(ResultCode.UNAUTHORIZED, msg);
    }

    @ExceptionHandler(NotPermissionException.class)
    public Result<String> handleNotPermissionException(NotPermissionException e) {
        String msg = "权限不足: " + e.getMessage();
        log.warn(msg);
        return Result.failed(ResultCode.FORBIDDEN, msg);
    }

    @ExceptionHandler(NotRoleException.class)
    public Result<String> handleNotRoleException(NotRoleException e) {
        String msg = "角色不足: " + e.getMessage();
        log.warn(msg);
        return Result.failed(ResultCode.FORBIDDEN, msg);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidException(MethodArgumentNotValidException e) {
        BindingResult bindingResult = e.getBindingResult();
        String message = null;
        if (bindingResult.hasErrors()) {
            message = Objects.requireNonNull(bindingResult.getFieldError()).getDefaultMessage();
        }
        log.warn("参数校验异常: {}", message);
        return Result.failed(ResultCode.VALIDATE_FAILED, message);
    }
    
    @ExceptionHandler(BindException.class)
    public Result<String> handleBindException(BindException e) {
        BindingResult bindingResult = e.getBindingResult();
        String message = null;
        if (bindingResult.hasErrors()) {
            message = Objects.requireNonNull(bindingResult.getFieldError()).getDefaultMessage();
        }
        log.warn("参数绑定异常: {}", message);
        return Result.failed(ResultCode.VALIDATE_FAILED, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<String> handleConstraintViolationException(ConstraintViolationException e) {
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        String message = violations.stream().findFirst().map(ConstraintViolation::getMessage).orElse("参数检验失败");
        log.warn("约束校验异常: {}", message);
        return Result.failed(ResultCode.VALIDATE_FAILED, message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<String> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        String message = "参数类型不匹配: " + e.getName();
        log.warn(message);
        return Result.failed(ResultCode.VALIDATE_FAILED, message);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<String> handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        String message = "缺少必填参数: " + e.getParameterName();
        log.warn(message);
        return Result.failed(ResultCode.VALIDATE_FAILED, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<String> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        String message = "请求体格式错误或缺失";
        log.warn(message + ": {}", e.getMessage());
        return Result.failed(ResultCode.VALIDATE_FAILED, message);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result<String> handleDuplicateKeyException(DuplicateKeyException e) {
        log.warn("数据重复: {}", e.getMessage());
        return Result.failed("数据已存在，请勿重复操作");
    }

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.failed(ResultCode.FAILED, "系统繁忙，请稍后重试");
    }
}
