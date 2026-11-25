package com.football.controller;

import com.football.common.Result;
import com.football.entity.SysMenu;
import com.football.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 系统菜单控制器
 * 提供菜单管理及角色菜单分配接口
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService menuService;

    /** 获取所有菜单（树形） */
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        return Result.success(menuService.findAllTree());
    }

    /** 获取所有菜单（平铺） */
    @GetMapping("/all")
    public Result<List<SysMenu>> all() {
        return Result.success(menuService.findAll());
    }

    /** 根据角色ID获取菜单树 */
    @GetMapping("/role/{roleId}")
    public Result<List<SysMenu>> findByRole(@PathVariable Long roleId) {
        return Result.success(menuService.findTreeByRoleId(roleId));
    }

    /** 获取角色已分配的菜单ID列表 */
    @GetMapping("/roleMenuIds/{roleId}")
    public Result<List<Long>> roleMenuIds(@PathVariable Long roleId) {
        return Result.success(menuService.findMenuIdsByRoleId(roleId));
    }

    /** 为角色分配菜单 */
    @PostMapping("/assign")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.parseLong(params.get("roleId").toString());
        List<Long> menuIds = (List<Long>) params.get("menuIds");
        menuService.assignMenus(roleId, menuIds);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<SysMenu> findById(@PathVariable Long id) {
        return Result.success(menuService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody SysMenu menu) {
        menuService.add(menu);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody SysMenu menu) {
        menuService.update(menu);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        menuService.delete(id);
        return Result.success();
    }
}
