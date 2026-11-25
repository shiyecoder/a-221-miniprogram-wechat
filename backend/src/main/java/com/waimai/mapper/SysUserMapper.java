package com.waimai.mapper;

import com.waimai.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统用户 Mapper 接口
 */
@Mapper
public interface SysUserMapper {

    /** 根据用户名查询用户 */
    SysUser selectByUsername(@Param("username") String username);

    /** 根据ID查询用户（含角色名称） */
    SysUser selectById(@Param("id") Long id);

    /** 新增用户 */
    int insert(SysUser user);

    /** 更新用户信息 */
    int update(SysUser user);

    /** 更新密码 */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /** 更新头像 */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /** 查询用户列表 */
    List<SysUser> selectList(@Param("username") String username, @Param("status") Integer status, @Param("roleId") Long roleId);

    /** 统计用户总数 */
    int countTotal();

    /** 统计今日新增用户数（微信用户） */
    int countTodayNewWxUsers();
}
