package com.niit.hcw.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

public class BaseController<S extends IService<T>, T> {

    protected S service;

    @Autowired
    public void setService(S service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "新增实体", description = "创建一条记录")
    public Result<Boolean> save(@RequestBody T entity) {
        return Result.success(service.save(entity));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除实体", description = "根据ID删除记录")
    public Result<Boolean> remove(@PathVariable @Parameter(description = "主键ID") Long id) {
        return Result.success(service.removeById(id));
    }

    @PutMapping
    @Operation(summary = "更新实体", description = "根据主键更新记录")
    public Result<Boolean> update(@RequestBody T entity) {
        return Result.success(service.updateById(entity));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询实体", description = "根据ID查询单条记录")
    public Result<T> get(@PathVariable @Parameter(description = "主键ID") Long id) {
        return Result.success(service.getById(id));
    }

    @GetMapping("/list")
    @Operation(summary = "列表查询", description = "查询全部记录列表")
    public Result<List<T>> list() {
        return Result.success(service.list());
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询", description = "按页查询记录")
    public Result<IPage<T>> page(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页码") Integer current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页条数") Integer size) {
        return Result.success(service.page(new Page<>(current, size)));
    }

    @PostMapping("/batch")
    @Operation(summary = "批量新增", description = "批量创建记录")
    public Result<Boolean> saveBatch(@RequestBody java.util.List<T> entities) {
        return Result.success(service.saveBatch(entities));
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除", description = "按ID集合批量删除")
    public Result<Boolean> removeBatch(@RequestBody java.util.List<Long> ids) {
        return Result.success(service.removeByIds(ids));
    }

    @PutMapping("/status")
    @Operation(summary = "批量更新字段", description = "按ID集合批量更新指定字段值")
    public Result<Boolean> updateFieldBatch(@RequestBody java.util.Map<String, Object> payload) {
        Object idsObj = payload.get("ids");
        String field = String.valueOf(payload.get("field"));
        Object value = payload.get("value");
        java.util.List<Long> ids = new java.util.ArrayList<>();
        if (idsObj instanceof java.util.List) {
            for (Object o : (java.util.List<?>) idsObj) {
                if (o == null) continue;
                if (o instanceof Number) {
                    ids.add(((Number) o).longValue());
                } else {
                    try {
                        ids.add(Long.parseLong(o.toString()));
                    } catch (Exception ignored) {}
                }
            }
        }
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<T> uw = new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.in("id", ids).set(field, value);
        return Result.success(service.update(uw));
    }
}
