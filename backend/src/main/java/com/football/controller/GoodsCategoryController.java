package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.GoodsCategory;
import com.football.service.GoodsCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 商品分类控制器
 */
@RestController
@RequestMapping("/api/goods/category")
public class GoodsCategoryController {

    @Autowired
    private GoodsCategoryService categoryService;

    @GetMapping("/all")
    public Result<List<GoodsCategory>> findAll() {
        return Result.success(categoryService.findAll());
    }

    @GetMapping("/page")
    public Result<PageResult<GoodsCategory>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name) {
        return Result.success(categoryService.findPage(pageNum, pageSize, name));
    }

    @GetMapping("/{id}")
    public Result<GoodsCategory> findById(@PathVariable Long id) {
        return Result.success(categoryService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody GoodsCategory category) {
        categoryService.add(category);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody GoodsCategory category) {
        categoryService.update(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}
