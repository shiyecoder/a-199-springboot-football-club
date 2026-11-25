package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.Player;
import com.football.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 球员管理控制器
 */
@RestController
@RequestMapping("/api/player")
public class PlayerController {

    @Autowired
    private PlayerService playerService;

    @GetMapping("/page")
    public Result<PageResult<Player>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) Integer status) {
        return Result.success(playerService.findPage(pageNum, pageSize, name, position, status));
    }

    @GetMapping("/{id}")
    public Result<Player> findById(@PathVariable Long id) {
        return Result.success(playerService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody Player player) {
        playerService.add(player);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Player player) {
        playerService.update(player);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        playerService.delete(id);
        return Result.success();
    }
}
