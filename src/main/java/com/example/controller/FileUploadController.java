package com.example.controller;

import com.example.pojo.Result;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
public class FileUploadController {
    // 默认上传目录
    private static final String DEFAULT_UPLOAD_DIR = "D:\\java\\Big_event\\upload";
    
    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file, 
                                @RequestParam(value = "path", defaultValue = "") String path) throws IOException {
        // 把文件的内容存储到本地磁盘上
        String originalFilename = file.getOriginalFilename();
        // 保证文件的名字是唯一的，从而防止文件覆盖
        String filename = UUID.randomUUID().toString() + originalFilename.substring(originalFilename.lastIndexOf("."));
        
        // 构建上传目录路径
        String uploadPath = DEFAULT_UPLOAD_DIR;
        if (!path.isEmpty()) {
            uploadPath = uploadPath + File.separator + path;
        }
        
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        file.transferTo(new File(uploadDir, filename));
        
        // 构建返回的相对路径
        String relativePath = "/upload/";
        if (!path.isEmpty()) {
            relativePath = relativePath + path + "/";
        }
        relativePath = relativePath + filename;
        
        // 返回相对路径，前端可以通过服务器地址访问
        return Result.success(relativePath);
    }
}
