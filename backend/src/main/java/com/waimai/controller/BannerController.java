package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.Banner;
import com.waimai.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @GetMapping("/list")
    public Result<PageResult<Banner>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        PageResult<Banner> page = bannerService.list(pageNum, pageSize, title, status);
        return Result.success(page);
    }

    @PostMapping("/save")
    public Result<String> save(@RequestBody Banner banner) {
        bannerService.save(banner);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<String> update(@RequestBody Banner banner) {
        bannerService.update(banner);
        return Result.success();
    }

    @PutMapping("/status")
    public Result<String> updateStatus(@RequestBody Map<String, Object> params) {
        Banner banner = new Banner();
        banner.setId(Long.valueOf(params.get("id").toString()));
        banner.setStatus(Integer.valueOf(params.get("status").toString()));
        bannerService.update(banner);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        bannerService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/wx/list")
    public Result<List<Banner>> wxList() {
        List<Banner> list = bannerService.wxList();
        return Result.success(list);
    }
}
