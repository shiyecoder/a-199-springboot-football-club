package com.football.controller;

import com.football.common.Result;
import com.football.entity.SysUser;
import com.football.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 首页数据统计控制器
 * 提供Dashboard仪表盘所需的各项统计数据
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private SysUserService userService;
    @Autowired
    private PlayerService playerService;
    @Autowired
    private CoachService coachService;
    @Autowired
    private TrainingPlanService planService;
    @Autowired
    private AnnouncementService annService;
    @Autowired
    private GoodsService goodsService;
    @Autowired
    private OrdersService ordersService;
    @Autowired
    private TrainingRegistrationService regService;
    @Autowired
    private MemberRechargeService rechargeService;

    /** 获取总览统计数据 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userService.countTotal());
        data.put("memberCount", userService.countMembers());
        data.put("playerCount", playerService.countTotal());
        data.put("coachCount", coachService.countTotal());
        data.put("trainingCount", planService.countTotal());
        data.put("announcementCount", annService.countTotal());
        data.put("goodsCount", goodsService.countTotal());
        data.put("orderCount", ordersService.countTotal());
        return Result.success(data);
    }

    /** 获取图表数据 */
    @GetMapping("/charts")
    public Result<Map<String, Object>> charts() {
        Map<String, Object> data = new HashMap<>();
        data.put("userByRole", userService.countByRole());
        data.put("userByMonth", userService.countByMonth());
        data.put("playerByPosition", playerService.countByPosition());
        data.put("playerByStatus", playerService.countByStatus());
        data.put("trainingByType", planService.countByType());
        data.put("trainingByMonth", planService.countByMonth());
        data.put("announcementByType", annService.countByType());
        data.put("goodsSalesTop10", goodsService.salesTop10());
        data.put("orderByStatus", ordersService.countByStatus());
        data.put("salesByMonth", ordersService.salesByMonth());
        return Result.success(data);
    }

    /** 用户端首页数据 */
    @GetMapping("/user/{userId}")
    public Result<Map<String, Object>> userDashboard(@PathVariable Long userId) {
        Map<String, Object> data = new HashMap<>();
        SysUser user = userService.findById(userId);
        if (user != null) {
            data.put("balance", user.getBalance());
            data.put("isMember", user.getIsMember());
            data.put("memberExpireTime", user.getMemberExpireTime());
            data.put("realName", user.getRealName());
        }
        data.put("myOrderCount", ordersService.findPage(1, 1, null, userId, null).getTotal());
        data.put("myTrainingCount", regService.findPage(1, 1, null, userId).getTotal());
        return Result.success(data);
    }

    /** 教练端首页数据 */
    @GetMapping("/coach")
    public Result<Map<String, Object>> coachDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("playerCount", playerService.countTotal());
        data.put("trainingCount", planService.countTotal());
        data.put("playerByPosition", playerService.countByPosition());
        data.put("playerByStatus", playerService.countByStatus());
        data.put("trainingByType", planService.countByType());
        data.put("trainingByMonth", planService.countByMonth());
        return Result.success(data);
    }
}
