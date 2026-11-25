package com.waimai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waimai.common.PageResult;
import com.waimai.entity.SysMenu;
import com.waimai.entity.SysUser;
import com.waimai.mapper.SysUserMapper;
import com.waimai.service.SysMenuService;
import com.waimai.service.SysUserService;
import com.waimai.utils.JwtUtils;
import com.waimai.utils.Md5Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统用户 Service 实现类
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysMenuService sysMenuService;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public PageResult<SysUser> listPage(Integer pageNum, Integer pageSize, String username, Integer status, Long roleId) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.selectList(username, status, roleId);
        list.forEach(u -> u.setPassword(null));
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        // 根据用户名查询用户
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        // 校验密码（MD5加密后比对）
        if (!Md5Utils.verify(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        // 校验用户状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("该账号已被禁用，请联系管理员");
        }
        // 生成 JWT Token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRoleId());
        // 查询用户对应角色的菜单（树形结构）
        List<SysMenu> menus = sysMenuService.listByRoleId(user.getRoleId());
        // 构建返回数据，不返回密码
        user.setPassword(null);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);
        result.put("menus", menus);
        return result;
    }

    @Override
    public void register(SysUser user) {
        // 检查用户名是否已存在
        SysUser existing = sysUserMapper.selectByUsername(user.getUsername());
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        // MD5 加密密码
        user.setPassword(Md5Utils.md5(user.getPassword()));
        // 默认设置商家角色（role_id=2）和正常状态
        if (user.getRoleId() == null) {
            user.setRoleId(2L);
        }
        user.setStatus(1);
        sysUserMapper.insert(user);
    }

    @Override
    public SysUser getById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public void update(SysUser user) {
        sysUserMapper.update(user);
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 校验旧密码
        if (!Md5Utils.verify(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        // 更新为新密码
        sysUserMapper.updatePassword(userId, Md5Utils.md5(newPassword));
    }

    @Override
    public void updateAvatar(Long userId, String avatar) {
        sysUserMapper.updateAvatar(userId, avatar);
    }
}
