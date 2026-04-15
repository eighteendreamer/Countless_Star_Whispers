package com.llm.chat.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.llm.chat.dto.ApiResponse;
import com.llm.chat.exception.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/upload")
@Tag(name = "文件上传", description = "图片、头像等文件上传")
@cn.dev33.satoken.annotation.SaCheckLogin
public class FileUploadController {

    // 上传根目录（使用项目根目录）
    private static final String UPLOAD_BASE_DIR = System.getProperty("user.dir") + File.separator + "upload";
    private static final String AVATAR_DIR = "img" + File.separator + "avater_img";
    private static final String BACKGROUND_DIR = "img" + File.separator + "Background_img";
    
    // 允许的图片格式
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
    
    // 最大文件大小 20MB
    private static final long MAX_FILE_SIZE = 20 * 1024 * 1024;

    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    @Operation(summary = "上传头像", description = "上传用户或角色头像")
    public ApiResponse<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        // 验证登录
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 验证文件
        if (file.isEmpty()) {
            throw BusinessException.badRequest("请选择文件");
        }
        
        // 验证文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw BusinessException.badRequest("文件大小不能超过20MB");
        }
        
        // 获取原始文件名和扩展名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw BusinessException.badRequest("文件名无效");
        }
        
        String extension = getFileExtension(originalFilename);
        if (!isAllowedExtension(extension)) {
            throw BusinessException.badRequest("只支持 JPG、PNG、GIF、WEBP 格式的图片");
        }
        
        try {
            // 生成唯一文件名
            String filename = UUID.randomUUID().toString() + extension;
            
            // 构建完整路径（使用File.separator确保跨平台兼容）
            String relativePath = AVATAR_DIR + File.separator + filename;
            String fullPath = UPLOAD_BASE_DIR + File.separator + AVATAR_DIR + File.separator + filename;
            
            // 确保目录存在
            File uploadDir = new File(UPLOAD_BASE_DIR + File.separator + AVATAR_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
                log.info("创建上传目录: {}", uploadDir.getAbsolutePath());
            }
            
            // 保存文件
            File destFile = new File(fullPath);
            file.transferTo(destFile);
            
            log.info("文件上传成功: userId={}, filename={}, fullPath={}", userId, filename, fullPath);
            
            // 返回相对路径（用于前端访问和数据库存储，统一使用正斜杠）
            String webPath = "img/avater_img/" + filename;
            Map<String, String> result = new HashMap<>();
            result.put("url", "/" + webPath);  // 前端访问路径
            result.put("relativePath", webPath);  // 数据库存储路径
            result.put("filename", filename);
            
            return ApiResponse.success(result, "上传成功");
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw BusinessException.badRequest("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex).toLowerCase();
    }
    
    /**
     * 上传背景图
     */
    @PostMapping("/background")
    @Operation(summary = "上传背景图", description = "上传聊天或登录页背景图")
    public ApiResponse<Map<String, String>> uploadBackground(@RequestParam("file") MultipartFile file) {
        // 验证登录
        Long userId = StpUtil.getLoginIdAsLong();
        
        // 验证文件
        if (file.isEmpty()) {
            throw BusinessException.badRequest("请选择文件");
        }
        
        // 验证文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw BusinessException.badRequest("文件大小不能超过20MB");
        }
        
        // 获取原始文件名和扩展名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw BusinessException.badRequest("文件名无效");
        }
        
        String extension = getFileExtension(originalFilename);
        if (!isAllowedExtension(extension)) {
            throw BusinessException.badRequest("只支持 JPG、PNG、GIF、WEBP 格式的图片");
        }
        
        try {
            // 生成唯一文件名
            String filename = UUID.randomUUID().toString() + extension;
            
            // 构建完整路径
            String relativePath = BACKGROUND_DIR + File.separator + filename;
            String fullPath = UPLOAD_BASE_DIR + File.separator + BACKGROUND_DIR + File.separator + filename;
            
            // 确保目录存在
            File uploadDir = new File(UPLOAD_BASE_DIR + File.separator + BACKGROUND_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
                log.info("创建上传目录: {}", uploadDir.getAbsolutePath());
            }
            
            // 保存文件
            File destFile = new File(fullPath);
            file.transferTo(destFile);
            
            log.info("背景图上传成功: userId={}, filename={}, fullPath={}", userId, filename, fullPath);
            
            // 返回相对路径（统一使用正斜杠）
            String webPath = "img/Background_img/" + filename;
            Map<String, String> result = new HashMap<>();
            result.put("url", "/" + webPath);
            result.put("relativePath", webPath);
            result.put("filename", filename);
            
            return ApiResponse.success(result, "上传成功");
            
        } catch (IOException e) {
            log.error("背景图上传失败", e);
            throw BusinessException.badRequest("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查是否为允许的扩展名
     */
    private boolean isAllowedExtension(String extension) {
        for (String allowed : ALLOWED_EXTENSIONS) {
            if (allowed.equals(extension)) {
                return true;
            }
        }
        return false;
    }
}
