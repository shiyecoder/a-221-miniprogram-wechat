package com.waimai.entity;

import lombok.Data;
import java.util.Date;

/**
 * 菜品分类实体类
 * 对应数据库表 food_category
 */
@Data
public class FoodCategory {

    /** 分类ID */
    private Long id;

    /** 商家ID */
    private Long merchantId;

    /** 分类名称 */
    private String name;

    /** 排序号 */
    private Integer sortOrder;

    /** 状态：1-启用，0-禁用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 商家名称（非数据库字段，关联查询使用） */
    private String merchantName;
}
