package com.waimai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waimai.common.PageResult;
import com.waimai.entity.Food;
import com.waimai.mapper.FoodMapper;
import com.waimai.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜品 Service 实现类
 */
@Service
public class FoodServiceImpl implements FoodService {

    @Autowired
    private FoodMapper foodMapper;

    @Override
    public PageResult<Food> list(Integer pageNum, Integer pageSize, Long merchantId, Long categoryId, String name, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Food> list = foodMapper.selectList(merchantId, categoryId, name, status);
        PageInfo<Food> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public Food getById(Long id) {
        return foodMapper.selectById(id);
    }

    @Override
    public void save(Food food) {
        if (food.getStatus() == null) {
            food.setStatus(1);
        }
        if (food.getSales() == null) {
            food.setSales(0);
        }
        foodMapper.insert(food);
    }

    @Override
    public void update(Food food) {
        foodMapper.update(food);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        foodMapper.updateStatus(id, status);
    }

    @Override
    public void deleteById(Long id) {
        foodMapper.deleteById(id);
    }

    @Override
    public List<Food> wxSearch(String keyword) {
        return foodMapper.selectWxSearch(keyword);
    }

    @Override
    public List<Food> wxList(Long merchantId, Long categoryId) {
        return foodMapper.selectWxList(merchantId, categoryId);
    }

    @Override
    public List<Food> hotFoods(Integer limit) {
        if (limit == null) {
            limit = 10;
        }
        return foodMapper.selectHotFoods(limit);
    }
}
