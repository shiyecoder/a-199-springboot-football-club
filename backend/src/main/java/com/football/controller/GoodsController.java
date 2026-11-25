package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.Goods;
import com.football.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品管理控制器
 */
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    @GetMapping("/page")
    public Result<PageResult<Goods>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return Result.success(goodsService.findPage(pageNum, pageSize, name, categoryId, status));
    }

    @GetMapping("/{id}")
    public Result<Goods> findById(@PathVariable Long id) {
        return Result.success(goodsService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody Goods goods) {
        goodsService.add(goods);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Goods goods) {
        goodsService.update(goods);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        goodsService.delete(id);
        return Result.success();
    }
}
