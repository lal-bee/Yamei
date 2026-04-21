package com.example.mapper;

import com.example.entity.UserAddress;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户收货地址Mapper
 */
public interface UserAddressMapper {

    int insert(UserAddress address);

    int deleteById(Integer id);

    int updateById(UserAddress address);

    UserAddress selectById(Integer id);

    @Select("select * from user_address where user_id = #{userId} order by is_default desc, id desc")
    List<UserAddress> selectByUserId(Integer userId);

    @Update("update user_address set is_default = 0 where user_id = #{userId}")
    int clearDefault(Integer userId);

    @Update("update user_address set is_default = 1 where id = #{id}")
    int setDefault(Integer id);

    @Select("select * from user_address where user_id = #{userId} and is_default = 1 limit 1")
    UserAddress selectDefaultByUserId(Integer userId);
}
