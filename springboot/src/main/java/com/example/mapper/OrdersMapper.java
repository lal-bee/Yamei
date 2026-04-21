package com.example.mapper;

import com.example.entity.Orders;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 订单Mapper
 */
public interface OrdersMapper {

    int insert(Orders orders);

    int deleteById(Integer id);

    int updateById(Orders orders);

    Orders selectById(Integer id);

    @Select("select * from orders where order_no = #{orderNo}")
    Orders selectByOrderNo(String orderNo);

    List<Orders> selectAll(Orders orders);

    List<Orders> selectByUserId(@Param("userId") Integer userId, @Param("status") String status);

    @Update("update orders set status = #{status} where id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status);

    @Update("update orders set pay_status = 1, pay_time = now(), status = '待发货' where id = #{id}")
    int updatePayStatus(Integer id);

    // 统计相关
    @Select("select count(*) from orders where DATE(create_time) = CURDATE()")
    int countTodayOrders();

    @Select("select IFNULL(sum(total_amount), 0) from orders where pay_status = 1 and DATE(create_time) = CURDATE()")
    Double sumTodaySales();

    @Select("select count(*) from orders")
    int countAllOrders();

    @Select("select IFNULL(sum(total_amount), 0) from orders where pay_status = 1")
    Double sumAllSales();

    List<Map<String, Object>> selectSalesStatistics(@Param("days") Integer days);

    List<Map<String, Object>> selectOrderStatusStatistics();

    @Select("select count(*) from orders where status = #{status}")
    int countByStatus(@Param("status") String status);
}
