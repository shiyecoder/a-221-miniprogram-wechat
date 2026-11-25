package com.waimai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商家实体类
 * 对应数据库表 merchant
 */
@Data
public class Merchant {

    /** 商家ID */
    private Long id;

    /** 关联的系统用户ID */
    private Long userId;

    /** 商家名称 */
    private String name;

    /** 商家Logo */
    private String logo;

    /** 联系电话 */
    private String phone;

    /** 商家地址 */
    private String address;

    /** 商家描述 */
    private String description;

    /** 营业时间 */
    private String businessHours;

    /** 商家状态：0-待审核，1-正常营业，2-审核拒绝，3-已禁用 */
    private Integer status;

    /** 评分 */
    private BigDecimal rating;

    /** 月销量 */
    private Integer monthlySales;

    /** 配送费 */
    private BigDecimal deliveryFee;

    /** 起送价 */
    private BigDecimal minPrice;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 关联的登录账号用户名（非数据库字段） */
    private String username;
}
