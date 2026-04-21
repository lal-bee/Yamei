package com.example.mapper;

import com.example.entity.CustomOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 定制订单Mapper
 */
public interface CustomOrderMapper {

    int insert(CustomOrder customOrder);

    int deleteById(Integer id);

    int updateById(CustomOrder customOrder);

    CustomOrder selectById(Integer id);

    @Select("select * from custom_order where order_no = #{orderNo}")
    CustomOrder selectByOrderNo(String orderNo);

    List<CustomOrder> selectAll(CustomOrder customOrder);

    List<CustomOrder> selectByUserId(@Param("userId") Integer userId, @Param("status") String status);

    @Update("update custom_order set status = #{status} where id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    @Select("select count(*) from custom_order where status = #{status}")
    int countByStatus(@Param("status") String status);
}
