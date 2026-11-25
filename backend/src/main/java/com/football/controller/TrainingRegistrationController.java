package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.TrainingRegistration;
import com.football.service.TrainingRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 训练报名控制器
 */
@RestController
@RequestMapping("/api/training/registration")
public class TrainingRegistrationController {

    @Autowired
    private TrainingRegistrationService regService;

    @GetMapping("/page")
    public Result<PageResult<TrainingRegistration>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long trainingId,
            @RequestParam(required = false) Long userId) {
        return Result.success(regService.findPage(pageNum, pageSize, trainingId, userId));
    }

    /** 报名训练 */
    @PostMapping("/register")
    public Result<?> register(@RequestBody Map<String, Long> params) {
        Long trainingId = params.get("trainingId");
        Long userId = params.get("userId");
        String error = regService.register(trainingId, userId);
        return error == null ? Result.success() : Result.error(error);
    }

    /** 取消报名 */
    @PutMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id) {
        regService.cancel(id);
        return Result.success();
    }
}
