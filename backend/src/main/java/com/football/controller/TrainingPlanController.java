package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.TrainingPlan;
import com.football.service.TrainingPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 训练计划控制器
 */
@RestController
@RequestMapping("/api/training")
public class TrainingPlanController {

    @Autowired
    private TrainingPlanService planService;

    @GetMapping("/page")
    public Result<PageResult<TrainingPlan>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) Integer status) {
        return Result.success(planService.findPage(pageNum, pageSize, title, coachId, status));
    }

    @GetMapping("/{id}")
    public Result<TrainingPlan> findById(@PathVariable Long id) {
        return Result.success(planService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody TrainingPlan plan) {
        planService.add(plan);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody TrainingPlan plan) {
        planService.update(plan);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        planService.delete(id);
        return Result.success();
    }
}
