package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.SysRole;
import com.football.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 系统角色控制器
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService roleService;

    /** 获取所有角色（下拉选择用） */
    @GetMapping("/all")
    public Result<List<SysRole>> findAll() {
        return Result.success(roleService.findAll());
    }

    /** 分页查询 */
    @GetMapping("/page")
    public Result<PageResult<SysRole>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String roleName) {
        return Result.success(roleService.findPage(pageNum, pageSize, roleName));
    }

    @GetMapping("/{id}")
    public Result<SysRole> findById(@PathVariable Long id) {
        return Result.success(roleService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody SysRole role) {
        roleService.add(role);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody SysRole role) {
        roleService.update(role);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success();
    }
}
