package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.SysUser;
import com.football.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 系统用户控制器
 * 提供用户登录、注册、CRUD等接口
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService userService;

    /** 登录接口 */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        // 先检查状态给出精确提示
        String statusMsg = userService.checkLoginStatus(username, password);
        if (statusMsg != null) return Result.error(statusMsg);
        SysUser user = userService.login(username, password);
        if (user == null) return Result.error("用户名或密码错误");
        return Result.success(user);
    }

    /** 注册接口 */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        boolean success = userService.register(user);
        return success ? Result.success() : Result.error("用户名已存在");
    }

    /** 分页查询 */
    @GetMapping("/page")
    public Result<PageResult<SysUser>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String phone) {
        return Result.success(userService.findPage(pageNum, pageSize, username, realName, roleId, status, phone));
    }

    /** 根据ID查询 */
    @GetMapping("/{id}")
    public Result<SysUser> findById(@PathVariable Long id) {
        return Result.success(userService.findById(id));
    }

    /** 新增用户 */
    @PostMapping
    public Result<?> add(@RequestBody SysUser user) {
        int result = userService.add(user);
        return result > 0 ? Result.success() : Result.error("用户名已存在");
    }

    /** 更新用户 */
    @PutMapping
    public Result<?> update(@RequestBody SysUser user) {
        userService.update(user);
        return Result.success();
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<?> updatePassword(@RequestBody Map<String, String> params) {
        Long id = Long.parseLong(params.get("id"));
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        boolean success = userService.updatePassword(id, oldPassword, newPassword);
        return success ? Result.success() : Result.error("原密码错误");
    }

    /** 更新头像 */
    @PutMapping("/avatar")
    public Result<?> updateAvatar(@RequestBody Map<String, String> params) {
        Long id = Long.parseLong(params.get("id"));
        String avatar = params.get("avatar");
        userService.updateAvatar(id, avatar);
        return Result.success();
    }

    /** 审核用户（通过/拒绝） */
    @PutMapping("/audit")
    public Result<?> audit(@RequestBody Map<String, Object> params) {
        Long id = Long.parseLong(params.get("id").toString());
        Integer status = Integer.parseInt(params.get("status").toString());
        userService.audit(id, status);
        return Result.success();
    }

    /** 查询所有普通用户列表（不分页，用于教练查看学员/下拉选择） */
    @GetMapping("/listAll")
    public Result<?> listAll(@RequestParam(required = false) Long roleId) {
        return Result.success(userService.findPage(1, 9999, null, null, roleId, 1).getList());
    }

    /** 设置支付密码 */
    @PostMapping("/payPassword")
    public Result<?> setPayPassword(@RequestBody Map<String, String> params) {
        Long id = Long.parseLong(params.get("id"));
        String payPassword = params.get("payPassword");
        if (payPassword == null || payPassword.length() < 6) return Result.error("支付密码至少6位");
        userService.setPayPassword(id, payPassword);
        return Result.success();
    }

    /** 修改支付密码 */
    @PutMapping("/payPassword")
    public Result<?> updatePayPassword(@RequestBody Map<String, String> params) {
        Long id = Long.parseLong(params.get("id"));
        String oldPayPassword = params.get("oldPayPassword");
        String newPayPassword = params.get("newPayPassword");
        if (newPayPassword == null || newPayPassword.length() < 6) return Result.error("支付密码至少6位");
        boolean success = userService.updatePayPassword(id, oldPayPassword, newPayPassword);
        return success ? Result.success() : Result.error("原支付密码错误");
    }

    /** 验证支付密码 */
    @PostMapping("/verifyPayPassword")
    public Result<?> verifyPayPassword(@RequestBody Map<String, String> params) {
        Long id = Long.parseLong(params.get("id"));
        String payPassword = params.get("payPassword");
        boolean valid = userService.verifyPayPassword(id, payPassword);
        return valid ? Result.success() : Result.error("支付密码错误");
    }

    /** 查询是否已设置支付密码 */
    @GetMapping("/hasPayPassword/{id}")
    public Result<Boolean> hasPayPassword(@PathVariable Long id) {
        return Result.success(userService.hasPayPassword(id));
    }

    /** 查询用户余额 */
    @GetMapping("/balance/{id}")
    public Result<?> getBalance(@PathVariable Long id) {
        return Result.success(userService.getBalance(id));
    }

    /** 充值余额（模拟外部充值） */
    @PostMapping("/rechargeBalance")
    public Result<?> rechargeBalance(@RequestBody Map<String, String> params) {
        Long id = Long.parseLong(params.get("id"));
        java.math.BigDecimal amount = new java.math.BigDecimal(params.get("amount"));
        if (amount.compareTo(java.math.BigDecimal.ZERO) <= 0) return Result.error("充值金额必须大于0");
        boolean success = userService.rechargeBalance(id, amount);
        return success ? Result.success() : Result.error("充值失败");
    }
}
