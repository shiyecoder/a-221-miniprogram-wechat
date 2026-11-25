package com.waimai.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户收货地址实体类
 * 对应数据库表 user_address
 */
@Data
public class UserAddress {

    /** 地址ID */
    private Long id;

    /** 用户ID（微信用户ID） */
    private Long userId;

    /** 联系人姓名 */
    private String contactName;

    /** 联系人电话 */
    private String contactPhone;

    /** 详细地址 */
    private String address;

    /** 是否默认地址：1-是，0-否 */
    private Integer isDefault;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}
