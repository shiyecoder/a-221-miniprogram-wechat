package com.waimai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单明细实体类
 * 对应数据库表 order_item
 */
@Data
public class OrderItem {

    /** 明细ID */
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 菜品ID */
    private Long foodId;

    /** 菜品名称 */
    private String foodName;

    /** 菜品图片 */
    private String foodImage;

    /** 单价 */
    private BigDecimal price;

    /** 数量 */
    private Integer quantity;

    /** 小计金额 */
    private BigDecimal subtotal;

    /** 创建时间 */
    private Date createTime;
}
