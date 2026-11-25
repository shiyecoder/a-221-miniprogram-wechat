package com.waimai.service.impl;

import com.waimai.entity.UserAddress;
import com.waimai.mapper.UserAddressMapper;
import com.waimai.service.UserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户收货地址 Service 实现类
 */
@Service
public class UserAddressServiceImpl implements UserAddressService {

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Override
    public List<UserAddress> listByUserId(Long userId) {
        return userAddressMapper.selectByUserId(userId);
    }

    @Override
    @Transactional
    public void save(UserAddress address) {
        // 如果设为默认地址，先清除其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            userAddressMapper.clearDefault(address.getUserId());
        }
        userAddressMapper.insert(address);
    }

    @Override
    @Transactional
    public void update(UserAddress address) {
        // 如果设为默认地址，先清除其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            userAddressMapper.clearDefault(address.getUserId());
        }
        userAddressMapper.update(address);
    }

    @Override
    public void deleteById(Long id) {
        userAddressMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void setDefault(Long userId, Long id) {
        // 先清除所有默认，再设置指定地址为默认
        userAddressMapper.clearDefault(userId);
        userAddressMapper.setDefault(id);
    }
}
