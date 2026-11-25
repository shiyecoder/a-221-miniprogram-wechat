package com.waimai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 菜品实体类
 * 对应数据库表 food
 */
@Data
public class Food {

    /** 菜品ID */
    private Long id;

    /** 商家ID */
    private Long merchantId;

    /** 分类ID */
    private Long categoryId;

    /** 菜品名称 */
    private String name;

    /** 菜品图片 */
    private String image;

    /** 当前价格 */
    private BigDecimal price;

    /** 原价 */
    private BigDecimal originalPrice;

    /** 菜品描述 */
    private String description;

    /** 库存 */
    private Integer stock;

    /** 销量 */
    private Integer sales;

    /** 状态：1-上架，0-下架 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 分类名称（非数据库字段，关联查询使用） */
    private String categoryName;

    /** 商家名称（非数据库字段，关联查询使用） */
    private String merchantName;
}
