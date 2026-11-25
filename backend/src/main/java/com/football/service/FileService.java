package com.football.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传服务类
 * 处理图片及其他文件的上传保存
 */
@Service
public class FileService {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件到本地磁盘
     * @return 文件的相对访问路径
     */
    public String upload(MultipartFile file) throws IOException {
        String dateDir = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String dir = uploadPath + dateDir + "/";
        File dirFile = new File(dir);
        if (!dirFile.exists()) dirFile.mkdirs();
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null && originalFilename.contains(".") ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
        String newFilename = UUID.randomUUID().toString().replace("-", "") + ext;
        file.transferTo(new File(dir + newFilename));
        return dateDir + "/" + newFilename;
    }
}
