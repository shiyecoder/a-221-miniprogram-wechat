package com.waimai.entity;

import lombok.Data;
import java.util.Date;

/**
 * 系统用户实体类
 * 对应数据库表 sys_user（管理员和商家用户）
 */
@Data
public class SysUser {

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码（MD5加密存储） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像URL */
    private String avatar;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 角色ID */
    private Long roleId;

    /** 用户状态：1-正常，0-禁用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 角色名称（非数据库字段，关联查询使用） */
    private String roleName;
}
