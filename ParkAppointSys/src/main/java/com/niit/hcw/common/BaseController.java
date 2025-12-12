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
}
