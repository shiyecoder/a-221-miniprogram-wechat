package com.waimai.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 系统菜单实体类
 * 对应数据库表 sys_menu
 */
@Data
public class SysMenu {

    /** 菜单ID */
    private Long id;

    /** 父菜单ID，顶级菜单为0 */
    private Long parentId;

    /** 菜单名称 */
    private String name;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 菜单图标 */
    private String icon;

    /** 排序号 */
    private Integer sortOrder;

    /** 是否可见：1-可见，0-隐藏 */
    private Integer visible;

    /** 菜单状态：1-正常，0-禁用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 子菜单列表（非数据库字段，用于构建菜单树） */
    private List<SysMenu> children;
}
