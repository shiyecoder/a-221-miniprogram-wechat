package com.waimai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 购物车实体类
 * 对应数据库表 cart
 */
@Data
public class Cart {

    /** 购物车ID */
    private Long id;

    /** 用户ID（微信用户ID） */
    private Long userId;

    /** 商家ID */
    private Long merchantId;

    /** 菜品ID */
    private Long foodId;

    /** 数量 */
    private Integer quantity;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 菜品名称（非数据库字段） */
    private String foodName;

    /** 菜品图片（非数据库字段） */
    private String foodImage;

    /** 菜品单价（非数据库字段） */
    private BigDecimal foodPrice;

    /** 商家名称（非数据库字段） */
    private String merchantName;
}
