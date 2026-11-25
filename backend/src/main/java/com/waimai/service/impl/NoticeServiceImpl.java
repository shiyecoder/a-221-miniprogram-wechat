package com.waimai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waimai.common.PageResult;
import com.waimai.entity.Notice;
import com.waimai.mapper.NoticeMapper;
import com.waimai.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告 Service 实现类
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    @Override
    public PageResult<Notice> list(Integer pageNum, Integer pageSize, String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.selectList(title);
        PageInfo<Notice> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public void save(Notice notice) {
        if (notice.getStatus() == null) {
            notice.setStatus(0);
        }
        noticeMapper.insert(notice);
    }

    @Override
    public void update(Notice notice) {
        noticeMapper.update(notice);
    }

    @Override
    public void deleteById(Long id) {
        noticeMapper.deleteById(id);
    }

    @Override
    public List<Notice> wxList() {
        return noticeMapper.selectPublished();
    }
}
