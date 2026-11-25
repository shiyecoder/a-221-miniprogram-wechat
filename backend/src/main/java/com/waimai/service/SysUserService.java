package com.waimai.service;

import com.waimai.entity.SysUser;
import java.util.Map;

/**
 * 系统用户 Service 接口
 */
public interface SysUserService {

    /** 分页查询系统用户列表 */
    com.waimai.common.PageResult<SysUser> listPage(Integer pageNum, Integer pageSize, String username, Integer status, Long roleId);

    /** 登录验证，返回包含token、用户信息和菜单的Map */
    Map<String, Object> login(String username, String password);

    /** 注册商家用户 */
    void register(SysUser user);

    /** 根据ID获取用户信息 */
    SysUser getById(Long id);

    /** 更新用户信息 */
    void update(SysUser user);

    /** 修改密码 */
    void updatePassword(Long userId, String oldPassword, String newPassword);

    /** 更新头像 */
    void updateAvatar(Long userId, String avatar);
}
