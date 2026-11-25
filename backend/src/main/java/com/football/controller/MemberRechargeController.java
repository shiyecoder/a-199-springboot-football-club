package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.MemberRecharge;
import com.football.service.MemberRechargeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 会员充值控制器
 */
@RestController
@RequestMapping("/api/member/recharge")
public class MemberRechargeController {

    @Autowired
    private MemberRechargeService rechargeService;

    @GetMapping("/page")
    public Result<PageResult<MemberRecharge>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long userId) {
        return Result.success(rechargeService.findPage(pageNum, pageSize, userId));
    }

    @PostMapping
    public Result<?> recharge(@RequestBody java.util.Map<String, Object> params) {
        MemberRecharge recharge = new MemberRecharge();
        recharge.setUserId(Long.parseLong(params.get("userId").toString()));
        recharge.setAmount(new java.math.BigDecimal(params.get("amount").toString()));
        recharge.setDuration(Integer.parseInt(params.get("duration").toString()));
        String payPassword = (String) params.get("payPassword");
        String error = rechargeService.recharge(recharge, payPassword);
        return error == null ? Result.success() : Result.error(error);
    }
}
