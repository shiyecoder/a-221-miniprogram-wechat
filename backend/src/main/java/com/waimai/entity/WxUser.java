package com.waimai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 微信用户实体类
 * 对应数据库表 wx_user
 */
@Data
public class WxUser {

    /** 用户ID */
    private Long id;

    /** 微信openid */
    private String openid;

    /** 昵称 */
    private String nickname;

    /** 头像 */
    private String avatar;

    /** 手机号 */
    private String phone;

    /** 性别：0-未知，1-男，2-女 */
    private Integer gender;

    /** 账户余额 */
    private BigDecimal balance;

    /** 支付密码（MD5加密存储） */
    private String payPassword;

    /** 状态：1-正常，0-禁用 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 是否已设置支付密码（非数据库字段，用于返回前端） */
    private Boolean hasPayPassword;
}
