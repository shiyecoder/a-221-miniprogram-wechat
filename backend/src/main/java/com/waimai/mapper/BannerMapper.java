package com.waimai.mapper;

import com.waimai.entity.Banner;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface BannerMapper {
    List<Banner> selectList(@Param("title") String title, @Param("status") Integer status);
    Banner selectById(@Param("id") Long id);
    int insert(Banner banner);
    int update(Banner banner);
    int deleteById(@Param("id") Long id);
    List<Banner> selectWxList();
}
