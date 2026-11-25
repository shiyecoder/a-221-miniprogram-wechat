package com.waimai.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waimai.common.PageResult;
import com.waimai.entity.Merchant;
import com.waimai.mapper.MerchantMapper;
import com.waimai.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商家 Service 实现类
 */
@Service
public class MerchantServiceImpl implements MerchantService {

    @Autowired
    private MerchantMapper merchantMapper;

    @Override
    public PageResult<Merchant> list(Integer pageNum, Integer pageSize, String name, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Merchant> list = merchantMapper.selectList(name, status);
        PageInfo<Merchant> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public Merchant getById(Long id) {
        return merchantMapper.selectById(id);
    }

    @Override
    public void save(Merchant merchant) {
        // 默认状态：待审核
        if (merchant.getStatus() == null) {
            merchant.setStatus(0);
        }
        // 默认初始值
        if (merchant.getMonthlySales() == null) {
            merchant.setMonthlySales(0);
        }
        merchantMapper.insert(merchant);
    }

    @Override
    public void update(Merchant merchant) {
        merchantMapper.update(merchant);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        merchantMapper.updateStatus(id, status);
    }

    @Override
    public List<Merchant> wxList(String name) {
        return merchantMapper.selectWxList(name);
    }

    @Override
    public Merchant getByUserId(Long userId) {
        return merchantMapper.selectByUserId(userId);
    }
}
