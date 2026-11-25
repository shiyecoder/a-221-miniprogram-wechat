package com.waimai.entity;

import lombok.Data;
import java.util.Date;

/**
 * 系统角色实体类
 * 对应数据库表 sys_role
 */
@Data
public class SysRole {

    /** 角色ID */
    private Long id;

    /** 角色名称 */
    private String roleName;

    /** 角色标识 */
    private String roleKey;

    /** 角色描述 */
    private String description;

    /** 角色状态：1-正常，0-禁用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}
