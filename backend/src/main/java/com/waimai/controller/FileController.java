package com.waimai.controller;

import com.waimai.common.Result;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件控制器
 * 处理文件上传和下载/预览功能
 * 文件保存路径：D:\基于微信小程序的外卖点餐系统
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传保存路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 文件上传
     * 生成 UUID 唯一文件名，保存到指定目录
     * 返回文件访问URL
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        try {
            // 获取原始文件名和扩展名
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            // 生成唯一文件名：UUID + 扩展名
            String newFilename = UUID.randomUUID().toString().replace("-", "") + ext;
            // 确保目录存在
            File destDir = new File(uploadPath);
            if (!destDir.exists()) {
                destDir.mkdirs();
            }
            // 保存文件
            File destFile = new File(uploadPath + newFilename);
            file.transferTo(destFile);
            // 返回文件信息
            Map<String, String> data = new HashMap<>();
            data.put("fileName", newFilename);
            data.put("originalName", originalFilename);
            data.put("url", "/uploads/" + newFilename);
            return Result.success(data);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 文件下载/预览
     * 根据文件名从上传目录读取文件并输出到响应流
     */
    @GetMapping("/download/{filename}")
    public void download(@PathVariable String filename, HttpServletResponse response) {
        File file = new File(uploadPath + filename);
        if (!file.exists()) {
            response.setStatus(404);
            return;
        }
        try {
            // 根据扩展名设置响应类型
            String ext = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
            switch (ext) {
                case "jpg", "jpeg" -> response.setContentType(MediaType.IMAGE_JPEG_VALUE);
                case "png" -> response.setContentType(MediaType.IMAGE_PNG_VALUE);
                case "gif" -> response.setContentType(MediaType.IMAGE_GIF_VALUE);
                default -> response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            }
            // 读取文件并写入响应输出流
            FileInputStream fis = new FileInputStream(file);
            IOUtils.copy(fis, response.getOutputStream());
            fis.close();
            response.getOutputStream().flush();
        } catch (IOException e) {
            response.setStatus(500);
        }
    }
}
