package com.waimai.service;

import com.waimai.common.PageResult;
import com.waimai.entity.Notice;

import java.util.List;

/**
 * 公告 Service 接口
 */
public interface NoticeService {

    /** 分页查询公告列表 */
    PageResult<Notice> list(Integer pageNum, Integer pageSize, String title);

    /** 新增公告 */
    void save(Notice notice);

    /** 更新公告 */
    void update(Notice notice);

    /** 删除公告 */
    void deleteById(Long id);

    /** 微信端：查询已发布的公告 */
    List<Notice> wxList();
}
