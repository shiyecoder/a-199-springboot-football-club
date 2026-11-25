package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.MatchSchedule;
import com.football.service.MatchScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/match")
public class MatchScheduleController {

    @Autowired
    private MatchScheduleService matchService;

    @GetMapping("/page")
    public Result<PageResult<MatchSchedule>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String matchType,
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) Integer status) {
        return Result.success(matchService.findPage(pageNum, pageSize, title, matchType, coachId, status));
    }

    @GetMapping("/{id}")
    public Result<MatchSchedule> findById(@PathVariable Long id) {
        return Result.success(matchService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody MatchSchedule match) {
        matchService.add(match);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody MatchSchedule match) {
        matchService.update(match);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        matchService.delete(id);
        return Result.success();
    }
}
