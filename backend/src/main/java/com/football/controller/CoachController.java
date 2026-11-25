package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.Coach;
import com.football.service.CoachService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 教练管理控制器
 */
@RestController
@RequestMapping("/api/coach")
public class CoachController {

    @Autowired
    private CoachService coachService;

    @GetMapping("/page")
    public Result<PageResult<Coach>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        return Result.success(coachService.findPage(pageNum, pageSize, name, status));
    }

    /** 获取所有在职教练（下拉选择用） */
    @GetMapping("/all")
    public Result<List<Coach>> findAll() {
        return Result.success(coachService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Coach> findById(@PathVariable Long id) {
        return Result.success(coachService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody Coach coach) {
        coachService.add(coach);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Coach coach) {
        coachService.update(coach);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        coachService.delete(id);
        return Result.success();
    }
}
