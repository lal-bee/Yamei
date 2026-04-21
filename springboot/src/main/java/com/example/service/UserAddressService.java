package com.example.service;

import com.example.entity.UserAddress;
import com.example.mapper.UserAddressMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户收货地址Service
 */
@Service
public class UserAddressService {

    @Resource
    private UserAddressMapper userAddressMapper;

    @Transactional
    public void add(UserAddress address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            userAddressMapper.clearDefault(address.getUserId());
        }
        userAddressMapper.insert(address);
    }

    public void deleteById(Integer id) {
        userAddressMapper.deleteById(id);
    }

    @Transactional
    public void updateById(UserAddress address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            userAddressMapper.clearDefault(address.getUserId());
        }
        userAddressMapper.updateById(address);
    }

    public UserAddress selectById(Integer id) {
        return userAddressMapper.selectById(id);
    }

    public List<UserAddress> selectByUserId(Integer userId) {
        return userAddressMapper.selectByUserId(userId);
    }

    @Transactional
    public void setDefault(Integer id, Integer userId) {
        userAddressMapper.clearDefault(userId);
        userAddressMapper.setDefault(id);
    }

    public UserAddress selectDefaultByUserId(Integer userId) {
        return userAddressMapper.selectDefaultByUserId(userId);
    }
}
