package com.waimai.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Banner {
    private Long id;
    private String title;
    private String image;
    /** 跳转类型：0-不跳转，1-商家，2-菜品 */
    private Integer linkType;
    private Long linkId;
    private Integer sortOrder;
    /** 状态：1-启用，0-禁用 */
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
