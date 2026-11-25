package com.waimai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waimai.common.PageResult;
import com.waimai.entity.Review;
import com.waimai.mapper.ReviewMapper;
import com.waimai.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评价 Service 实现类
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    public PageResult<Review> list(Integer pageNum, Integer pageSize, Long merchantId, Integer rating) {
        PageHelper.startPage(pageNum, pageSize);
        List<Review> list = reviewMapper.selectList(merchantId, rating);
        PageInfo<Review> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public void reply(Long id, String reply) {
        reviewMapper.reply(id, reply);
    }

    @Override
    public void deleteById(Long id) {
        reviewMapper.deleteById(id);
    }

    @Override
    public void save(Review review) {
        // 检查是否已评价
        Review existing = reviewMapper.selectByOrderId(review.getOrderId());
        if (existing != null) {
            throw new RuntimeException("该订单已评价，不能重复评价");
        }
        reviewMapper.insert(review);
    }

    @Override
    public List<Review> listByMerchantId(Long merchantId) {
        return reviewMapper.selectByMerchantId(merchantId);
    }

    @Override
    public Review getByOrderId(Long orderId) {
        return reviewMapper.selectByOrderId(orderId);
    }

    @Override
    public List<Review> listByUserId(Long userId) {
        return reviewMapper.selectByUserId(userId);
    }
}
