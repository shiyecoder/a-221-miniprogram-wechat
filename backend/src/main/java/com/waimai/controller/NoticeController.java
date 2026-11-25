package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.Notice;
import com.waimai.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告控制器
 * 管理公告的增删改查，以及微信小程序端的公告展示
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询公告列表（后台管理）
     */
    @GetMapping("/list")
    public Result<PageResult<Notice>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title) {
        PageResult<Notice> page = noticeService.list(pageNum, pageSize, title);
        return Result.success(page);
    }

    /**
     * 新增公告
     */
    @PostMapping("/save")
    public Result<String> save(@RequestBody Notice notice) {
        noticeService.save(notice);
        return Result.success();
    }

    /**
     * 更新公告
     */
    @PutMapping("/update")
    public Result<String> update(@RequestBody Notice notice) {
        noticeService.update(notice);
        return Result.success();
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        noticeService.deleteById(id);
        return Result.success();
    }

    /**
     * 微信小程序：获取已发布的公告列表
     */
    @GetMapping("/wx/list")
    public Result<List<Notice>> wxList() {
        List<Notice> list = noticeService.wxList();
        return Result.success(list);
    }
}
