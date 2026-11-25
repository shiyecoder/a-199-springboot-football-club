package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.CourseEnrollment;
import com.football.service.CourseEnrollmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/course/enrollment")
public class CourseEnrollmentController {

    @Autowired
    private CourseEnrollmentService enrollService;

    @GetMapping("/page")
    public Result<PageResult<CourseEnrollment>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long userId) {
        return Result.success(enrollService.findPage(pageNum, pageSize, courseId, userId));
    }

    @PostMapping("/enroll")
    public Result<?> enroll(@RequestBody Map<String, Long> params) {
        Long courseId = params.get("courseId");
        Long userId = params.get("userId");
        String error = enrollService.enroll(courseId, userId);
        return error == null ? Result.success() : Result.error(error);
    }

    @PutMapping("/drop/{id}")
    public Result<?> drop(@PathVariable Long id) {
        enrollService.drop(id);
        return Result.success();
    }
}
