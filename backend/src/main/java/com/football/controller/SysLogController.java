package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.SysLog;
import com.football.service.SysLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/log")
public class SysLogController {

    @Autowired
    private SysLogService sysLogService;

    @GetMapping("/page")
    public Result<PageResult<SysLog>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation) {
        return Result.success(sysLogService.findPage(pageNum, pageSize, username, operation));
    }

    @DeleteMapping
    public Result<?> delete(@RequestBody List<Long> ids) {
        sysLogService.deleteByIds(ids);
        return Result.success();
    }
}
