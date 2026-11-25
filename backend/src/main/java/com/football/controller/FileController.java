package com.football.controller;

import com.football.common.Result;
import com.football.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Autowired
    private FileService fileService;

    /** 文件上传接口 */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        try {
            String path = fileService.upload(file);
            return Result.success(path);
        } catch (Exception e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
