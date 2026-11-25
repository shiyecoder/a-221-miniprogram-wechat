package com.waimai.mapper;

import com.waimai.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告 Mapper 接口
 */
@Mapper
public interface NoticeMapper {

    /** 分页查询公告列表 */
    List<Notice> selectList(@Param("title") String title);

    /** 根据ID查询公告 */
    Notice selectById(@Param("id") Long id);

    /** 新增公告 */
    int insert(Notice notice);

    /** 更新公告 */
    int update(Notice notice);

    /** 删除公告 */
    int deleteById(@Param("id") Long id);

    /** 微信端：查询已发布的公告 */
    List<Notice> selectPublished();
}
