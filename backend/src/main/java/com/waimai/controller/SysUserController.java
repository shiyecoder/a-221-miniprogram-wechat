package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.SysUser;
import com.waimai.service.SysUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

/**
 * 系统用户控制器
 * 处理个人信息查看、修改、头像上传等操作
 */
@RestController
@RequestMapping("/api/sys-user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /** 文件上传路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 分页查询系统用户列表（支持用户名、状态、角色筛选）
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long roleId) {
        PageResult<SysUser> page = sysUserService.listPage(pageNum, pageSize, username, status, roleId);
        return Result.success(page);
    }

    /**
     * 切换系统用户状态（启用/禁用）
     */
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer newStatus = Integer.valueOf(params.get("status").toString());
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(newStatus);
        sysUserService.update(user);
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    public Result<SysUser> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SysUser user = sysUserService.getById(userId);
        return Result.success(user);
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody SysUser user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        sysUserService.update(user);
        return Result.success();
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<String> updatePassword(@RequestBody Map<String, String> passwordForm, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String oldPassword = passwordForm.get("oldPassword");
        String newPassword = passwordForm.get("newPassword");
        if (oldPassword == null || newPassword == null) {
            return Result.error("请填写原密码和新密码");
        }
        sysUserService.updatePassword(userId, oldPassword, newPassword);
        return Result.success();
    }

    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) throws IOException {
        Long userId = (Long) request.getAttribute("userId");
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
        String newFilename = UUID.randomUUID().toString().replace("-", "") + ext;
        // 保存文件
        File dest = new File(uploadPath + newFilename);
        if (!dest.getParentFile().exists()) {
            dest.getParentFile().mkdirs();
        }
        file.transferTo(dest);
        // 更新用户头像
        String avatarUrl = "/uploads/" + newFilename;
        sysUserService.updateAvatar(userId, avatarUrl);
        return Result.success(avatarUrl);
    }
}
