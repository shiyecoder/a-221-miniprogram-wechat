package com.waimai.service;

import com.waimai.common.PageResult;
import com.waimai.entity.Review;

import java.util.List;

/**
 * 评价 Service 接口
 */
public interface ReviewService {

    /** 分页查询评价列表（支持商家和评分筛选） */
    PageResult<Review> list(Integer pageNum, Integer pageSize, Long merchantId, Integer rating);

    /** 回复评价 */
    void reply(Long id, String reply);

    /** 删除评价 */
    void deleteById(Long id);

    /** 微信端：提交评价 */
    void save(Review review);

    /** 微信端：查询商家评价列表 */
    List<Review> listByMerchantId(Long merchantId);

    /** 微信端：根据订单ID查询评价 */
    Review getByOrderId(Long orderId);

    /** 微信端：查询用户所有评价 */
    List<Review> listByUserId(Long userId);
}
