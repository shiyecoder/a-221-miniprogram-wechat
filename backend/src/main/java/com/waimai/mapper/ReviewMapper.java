package com.waimai.mapper;

import com.waimai.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 评价 Mapper 接口
 */
@Mapper
public interface ReviewMapper {

    /** 分页查询评价列表（支持商家和评分筛选） */
    List<Review> selectList(@Param("merchantId") Long merchantId, @Param("rating") Integer rating);

    /** 根据ID查询评价 */
    Review selectById(@Param("id") Long id);

    /** 新增评价 */
    int insert(Review review);

    /** 回复评价 */
    int reply(@Param("id") Long id, @Param("reply") String reply);

    /** 删除评价 */
    int deleteById(@Param("id") Long id);

    /** 根据订单ID查询评价 */
    Review selectByOrderId(@Param("orderId") Long orderId);

    /** 批量查询已评价的订单ID */
    List<Long> selectReviewedOrderIds(@Param("orderIds") List<Long> orderIds);

    /** 微信端：根据用户ID查询评价列表 */
    List<Review> selectByUserId(@Param("userId") Long userId);

    /** 微信端：根据商家ID查询评价列表 */
    List<Review> selectByMerchantId(@Param("merchantId") Long merchantId);

    /** 商家端：统计评价总数 */
    int countByMerchant(@Param("merchantId") Long merchantId);

    /** 商家端：统计平均评分 */
    Double avgRatingByMerchant(@Param("merchantId") Long merchantId);

    /** 商家端：最新评价列表 */
    List<Review> selectRecentByMerchant(@Param("merchantId") Long merchantId, @Param("limit") Integer limit);
}
