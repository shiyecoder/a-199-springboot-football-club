package com.football.controller;

import com.football.common.PageResult;
import com.football.common.Result;
import com.football.entity.Announcement;
import com.football.entity.AnnouncementComment;
import com.football.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService annService;

    @GetMapping("/page")
    public Result<PageResult<Announcement>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        return Result.success(annService.findPage(pageNum, pageSize, title, type, status));
    }

    @GetMapping("/{id}")
    public Result<Announcement> findById(@PathVariable Long id) {
        return Result.success(annService.findById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody Announcement ann) {
        annService.add(ann);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Announcement ann) {
        annService.update(ann);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        annService.delete(id);
        return Result.success();
    }

    @GetMapping("/comments/{announcementId}")
    public Result<List<AnnouncementComment>> getComments(@PathVariable Long announcementId) {
        return Result.success(annService.findComments(announcementId));
    }

    @PostMapping("/comment")
    public Result<?> addComment(@RequestBody AnnouncementComment comment) {
        annService.addComment(comment);
        return Result.success();
    }

    @DeleteMapping("/comment/{id}")
    public Result<?> deleteComment(@PathVariable Long id) {
        annService.deleteComment(id);
        return Result.success();
    }
}
