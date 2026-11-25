package com.waimai.entity;

import lombok.Data;
import java.util.Date;

/**
 * 评价实体类
 * 对应数据库表 review
 */
@Data
public class Review {

    /** 评价ID */
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 用户ID（微信用户ID） */
    private Long userId;

    /** 商家ID */
    private Long merchantId;

    /** 评分（1-5） */
    private Integer rating;

    /** 评价内容 */
    private String content;

    /** 商家回复 */
    private String reply;

    /** 回复时间 */
    private Date replyTime;

    /** 状态：1-正常，0-隐藏 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 用户昵称（非数据库字段） */
    private String userNickname;

    /** 用户头像（非数据库字段） */
    private String userAvatar;

    /** 订单编号（非数据库字段） */
    private String orderNo;

    /** 商家名称（非数据库字段） */
    private String merchantName;
}
