package com.waimai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 优惠券实体类
 * 对应数据库表 coupon
 */
@Data
public class Coupon {

    /** 优惠券ID */
    private Long id;

    /** 商家ID */
    private Long merchantId;

    /** 优惠券名称 */
    private String name;

    /** 类型：1-满减券，2-折扣券 */
    private Integer type;

    /** 使用门槛金额 */
    private BigDecimal threshold;

    /** 优惠金额或折扣 */
    private BigDecimal discount;

    /** 发放总量 */
    private Integer totalCount;

    /** 剩余数量 */
    private Integer remainCount;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    /** 状态：1-启用，0-禁用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 商家名称（非数据库字段） */
    private String merchantName;
}
