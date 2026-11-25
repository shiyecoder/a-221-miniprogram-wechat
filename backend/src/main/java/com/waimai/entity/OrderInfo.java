package com.waimai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单信息实体类
 * 对应数据库表 order_info
 */
@Data
public class OrderInfo {

    /** 订单ID */
    private Long id;

    /** 订单编号 */
    private String orderNo;

    /** 用户ID（微信用户ID） */
    private Long userId;

    /** 商家ID */
    private Long merchantId;

    /** 地址ID */
    private Long addressId;

    /** 联系人姓名 */
    private String contactName;

    /** 联系人电话 */
    private String contactPhone;

    /** 配送地址 */
    private String deliveryAddress;

    /** 商品总金额 */
    private BigDecimal totalAmount;

    /** 配送费 */
    private BigDecimal deliveryFee;

    /** 优惠券抵扣金额 */
    private BigDecimal couponAmount;

    /** 实付金额 */
    private BigDecimal payAmount;

    /** 订单状态：0-待支付，1-待接单，2-制作中，3-配送中，4-已完成，5-已取消 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 支付时间 */
    private Date payTime;

    /** 接单时间 */
    private Date acceptTime;

    /** 配送时间 */
    private Date deliverTime;

    /** 完成时间 */
    private Date finishTime;

    /** 取消时间 */
    private Date cancelTime;

    /** 取消原因 */
    private String cancelReason;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 订单明细列表（非数据库字段） */
    private List<OrderItem> items;

    /** 是否已评价（非数据库字段） */
    private Boolean reviewed;

    /** 商家名称（非数据库字段） */
    private String merchantName;

    /** 商家Logo（非数据库字段） */
    private String merchantLogo;

    /** 用户昵称（非数据库字段） */
    private String userNickname;
}
