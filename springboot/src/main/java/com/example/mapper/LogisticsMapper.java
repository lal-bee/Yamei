package com.example.mapper;

import com.example.entity.Logistics;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 物流信息Mapper
 */
public interface LogisticsMapper {

    int insert(Logistics logistics);

    int deleteById(Integer id);

    int updateById(Logistics logistics);

    Logistics selectById(Integer id);

    @Select("select * from logistics where order_id = #{orderId} and order_type = #{orderType}")
    Logistics selectByOrderId(@Param("orderId") Integer orderId, @Param("orderType") String orderType);

    List<Logistics> selectAll(Logistics logistics);
}
