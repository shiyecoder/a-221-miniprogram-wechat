package com.waimai.service;

import com.waimai.common.PageResult;
import com.waimai.entity.Banner;
import java.util.List;

public interface BannerService {
    PageResult<Banner> list(Integer pageNum, Integer pageSize, String title, Integer status);
    void save(Banner banner);
    void update(Banner banner);
    void deleteById(Long id);
    List<Banner> wxList();
}
