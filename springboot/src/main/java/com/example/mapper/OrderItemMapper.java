package com.example.mapper;

import com.example.entity.OrderItem;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单商品项Mapper
 */
public interface OrderItemMapper {

    int insert(OrderItem orderItem);

    int batchInsert(List<OrderItem> items);

    @Delete("delete from order_item where order_id = #{orderId}")
    int deleteByOrderId(Integer orderId);

    @Select("select * from order_item where order_id = #{orderId}")
    List<OrderItem> selectByOrderId(Integer orderId);
}
