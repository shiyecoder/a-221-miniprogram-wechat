package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.entity.Review;
import com.waimai.service.ReviewService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 评价控制器
 * 管理评价的查询、回复、删除，以及微信小程序端的评价提交和查看
 */
@RestController
@RequestMapping("/api/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 分页查询评价列表（后台管理，支持商家和评分筛选）
     */
    @GetMapping("/list")
    public Result<PageResult<Review>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Integer rating) {
        PageResult<Review> page = reviewService.list(pageNum, pageSize, merchantId, rating);
        return Result.success(page);
    }

    /**
     * 回复评价
     */
    @PostMapping("/reply")
    public Result<String> reply(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String replyContent = params.get("reply").toString();
        reviewService.reply(id, replyContent);
        return Result.success();
    }

    /**
     * 删除评价
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        reviewService.deleteById(id);
        return Result.success();
    }

    /**
     * 微信小程序：提交评价
     */
    @PostMapping("/wx/save")
    public Result<String> wxSave(@RequestBody Review review, HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        review.setUserId(wxUserId);
        reviewService.save(review);
        return Result.success();
    }

    /**
     * 微信小程序：查询商家评价列表
     */
    @GetMapping("/wx/food/{merchantId}")
    public Result<List<Review>> wxListByMerchant(@PathVariable Long merchantId) {
        List<Review> list = reviewService.listByMerchantId(merchantId);
        return Result.success(list);
    }

    /**
     * 微信小程序：根据订单ID查询评价
     */
    @GetMapping("/wx/order/{orderId}")
    public Result<Review> wxGetByOrderId(@PathVariable Long orderId) {
        Review review = reviewService.getByOrderId(orderId);
        return Result.success(review);
    }

    /**
     * 微信小程序：查询当前用户的所有评价
     */
    @GetMapping("/wx/mine")
    public Result<List<Review>> wxMyReviews(HttpServletRequest request) {
        Long wxUserId = (Long) request.getAttribute("wxUserId");
        if (wxUserId == null) {
            return Result.error("请先登录");
        }
        List<Review> list = reviewService.listByUserId(wxUserId);
        return Result.success(list);
    }
}
