package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.SysUser;
import com.waimai.service.SysUserService;
import com.waimai.service.WxUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * 处理管理员/商家登录、注册及微信小程序登录
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private WxUserService wxUserService;

    /**
     * 管理员/商家登录
     * 验证用户名密码，返回 JWT Token、用户信息和菜单列表
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        if (username == null || password == null) {
            return Result.error("用户名和密码不能为空");
        }
        Map<String, Object> data = sysUserService.login(username, password);
        return Result.success(data);
    }

    /**
     * 商家注册
     * 创建商家用户账号
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }
        sysUserService.register(user);
        return Result.success();
    }

    /**
     * 微信小程序登录（模拟）
     * 使用手机号模拟微信登录，不存在的用户自动注册
     */
    @PostMapping("/wx/login")
    public Result<Map<String, Object>> wxLogin(@RequestBody Map<String, String> loginForm) {
        String phone = loginForm.get("phone");
        if (phone == null || phone.isEmpty()) {
            return Result.error("手机号不能为空");
        }
        String nickname = loginForm.get("nickname");
        String avatar = loginForm.get("avatar");
        Map<String, Object> data = wxUserService.wxLogin(phone, nickname, avatar);
        return Result.success(data);
    }
}
