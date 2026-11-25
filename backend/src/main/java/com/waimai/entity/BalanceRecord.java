package com.waimai.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 余额变动记录实体类
 * 对应数据库表 balance_record
 */
@Data
public class BalanceRecord {

    private Long id;

    /** 用户ID */
    private Long userId;

    /** 类型：1-充值 2-消费 3-退款 */
    private Integer type;

    /** 变动金额（正数） */
    private BigDecimal amount;

    /** 变动前余额 */
    private BigDecimal beforeBalance;

    /** 变动后余额 */
    private BigDecimal afterBalance;

    /** 关联订单ID */
    private Long orderId;

    /** 描述 */
    private String description;

    /** 创建时间 */
    private Date createTime;
}
