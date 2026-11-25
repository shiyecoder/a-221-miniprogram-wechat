package com.waimai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户优惠券实体类
 * 对应数据库表 user_coupon
 */
@Data
public class UserCoupon {

    /** 主键ID */
    private Long id;

    /** 用户ID（微信用户ID） */
    private Long userId;

    /** 优惠券ID */
    private Long couponId;

    /** 状态：0-未使用，1-已使用，2-已过期 */
    private Integer status;

    /** 使用时间 */
    private Date useTime;

    /** 关联订单ID */
    private Long orderId;

    /** 创建时间 */
    private Date createTime;

    /** 优惠券名称（非数据库字段） */
    private String couponName;

    /** 优惠券类型（非数据库字段） */
    private Integer couponType;

    /** 使用门槛（非数据库字段） */
    private BigDecimal threshold;

    /** 优惠金额（非数据库字段） */
    private BigDecimal discount;

    /** 结束时间（非数据库字段） */
    private Date endTime;

    /** 商家名称（非数据库字段） */
    private String merchantName;
}
