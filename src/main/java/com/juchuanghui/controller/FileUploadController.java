package com.juchuanghui.controller;

import cn.hutool.core.util.IdUtil;
import com.juchuanghui.common.BusinessException;
import com.juchuanghui.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传Controller
 */
@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传图片
     */
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只能上传图片文件");
        }

        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = IdUtil.fastSimpleUUID() + extension;

        // 保存文件
        File dest = Paths.get(uploadPath, "images", fileName).toFile();
        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }

        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new BusinessException("文件上传失败");
        }

        // 返回文件访问URL
        Map<String, String> result = new HashMap<>();
        result.put("url", "/upload/images/" + fileName);
        result.put("fileName", fileName);
        
        return Result.success(result);
    }

    /**
     * 上传资源文件
     */
    @PostMapping("/resource")
    public Result<Map<String, String>> uploadResource(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = IdUtil.fastSimpleUUID() + extension;

        // 保存文件
        File dest = Paths.get(uploadPath, "resources", fileName).toFile();
        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }

        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new BusinessException("文件上传失败");
        }

        // 返回文件访问URL
        Map<String, String> result = new HashMap<>();
        result.put("url", "/upload/resources/" + fileName);
        result.put("fileName", fileName);
        result.put("originalName", originalFilename);
        
        return Result.success(result);
    }

    /**
     * 上传视频
     */
    @PostMapping("/video")
    public Result<Map<String, String>> uploadVideo(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("video/")) {
            throw new BusinessException("只能上传视频文件");
        }

        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = IdUtil.fastSimpleUUID() + extension;

        // 保存文件
        File dest = Paths.get(uploadPath, "videos", fileName).toFile();
        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }

        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new BusinessException("视频上传失败");
        }

        // 返回文件访问URL
        Map<String, String> result = new HashMap<>();
        result.put("url", "/upload/videos/" + fileName);
        result.put("fileName", fileName);
        
        return Result.success(result);
    }
}
