package com.waimai.entity;

import lombok.Data;
import java.util.Date;

/**
 * 公告实体类
 * 对应数据库表 notice
 */
@Data
public class Notice {

    /** 公告ID */
    private Long id;

    /** 公告标题 */
    private String title;

    /** 公告内容 */
    private String content;

    /** 状态：1-已发布，0-草稿 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}
