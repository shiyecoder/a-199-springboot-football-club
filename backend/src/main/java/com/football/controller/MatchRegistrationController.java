package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.MatchRegistration;
import com.football.service.MatchRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/match/registration")
public class MatchRegistrationController {

    @Autowired
    private MatchRegistrationService service;

    @GetMapping("/page")
    public Result<PageResult<MatchRegistration>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long matchId,
            @RequestParam(required = false) Long userId) {
        return Result.success(service.findPage(pageNum, pageSize, matchId, userId));
    }

    @GetMapping("/list")
    public Result<List<MatchRegistration>> list(
            @RequestParam(required = false) Long matchId,
            @RequestParam(required = false) Long userId) {
        return Result.success(service.findList(matchId, userId));
    }

    @PostMapping
    public Result<?> register(@RequestParam Long matchId, @RequestParam Long userId) {
        String error = service.register(matchId, userId);
        return error == null ? Result.success() : Result.error(error);
    }

    @PutMapping("/status")
    public Result<?> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        service.updateStatus(id, status);
        return Result.success();
    }

    @PostMapping("/batch")
    public Result<?> batchRegister(@RequestBody Map<String, Object> params) {
        Long matchId = Long.valueOf(params.get("matchId").toString());
        @SuppressWarnings("unchecked")
        List<Long> userIds = ((List<?>) params.get("userIds")).stream()
                .map(id -> Long.valueOf(id.toString())).collect(Collectors.toList());
        service.batchRegister(matchId, userIds);
        return Result.success();
    }

    @PostMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id) {
        service.cancel(id);
        return Result.success();
    }

    @GetMapping("/count/{matchId}")
    public Result<Integer> count(@PathVariable Long matchId) {
        return Result.success(service.countByMatch(matchId));
    }
}
