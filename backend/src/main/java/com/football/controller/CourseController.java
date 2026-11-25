package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.Course;
import com.football.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @GetMapping("/page")
    public Result<PageResult<Course>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        return Result.success(courseService.findPage(pageNum, pageSize, name, coachId, category, status));
    }

    @GetMapping("/{id}")
    public Result<Course> findById(@PathVariable Long id) {
        return Result.success(courseService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody Course course) {
        courseService.add(course);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Course course) {
        courseService.update(course);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.success();
    }
}
