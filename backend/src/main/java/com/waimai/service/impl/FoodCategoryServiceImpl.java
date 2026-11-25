package com.waimai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waimai.common.PageResult;
import com.waimai.entity.FoodCategory;
import com.waimai.mapper.FoodCategoryMapper;
import com.waimai.service.FoodCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜品分类 Service 实现类
 */
@Service
public class FoodCategoryServiceImpl implements FoodCategoryService {

    @Autowired
    private FoodCategoryMapper foodCategoryMapper;

    @Override
    public PageResult<FoodCategory> list(Integer pageNum, Integer pageSize, Long merchantId, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<FoodCategory> list = foodCategoryMapper.selectList(merchantId, name);
        PageInfo<FoodCategory> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public List<FoodCategory> listAll(Long merchantId) {
        return foodCategoryMapper.selectAll(merchantId);
    }

    @Override
    public void save(FoodCategory category) {
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        foodCategoryMapper.insert(category);
    }

    @Override
    public void update(FoodCategory category) {
        foodCategoryMapper.update(category);
    }

    @Override
    public void deleteById(Long id) {
        foodCategoryMapper.deleteById(id);
    }

    @Override
    public List<FoodCategory> listByMerchantId(Long merchantId) {
        return foodCategoryMapper.selectByMerchantId(merchantId);
    }

    @Override
    public List<String> getDistinctNames() {
        return foodCategoryMapper.selectDistinctNames();
    }
}
