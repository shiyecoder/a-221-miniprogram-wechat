package com.waimai.entity;

import lombok.Data;
import java.util.Date;

/**
 * 角色菜单关联实体类
 * 对应数据库表 sys_role_menu
 */
@Data
public class SysRoleMenu {

    /** 主键ID */
    private Long id;

    /** 角色ID */
    private Long roleId;

    /** 菜单ID */
    private Long menuId;

    /** 创建时间 */
    private Date createTime;
}
