package com.example.service;

import cn.hutool.core.util.IdUtil;
import com.example.entity.*;
import com.example.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单Service
 */
@Service
public class OrdersService {

    @Resource
    private OrdersMapper ordersMapper;

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private CartMapper cartMapper;

    @Resource
    private LogisticsMapper logisticsMapper;

    @Transactional
    public Orders createOrder(Orders orders, List<OrderItem> items) {
        // 生成订单号
        orders.setOrderNo("YM" + IdUtil.getSnowflakeNextIdStr());
        orders.setStatus("待付款");
        orders.setPayStatus(0);
        
        // 计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                item.setProductName(product.getName());
                item.setProductImage(product.getCoverImage());
                item.setPrice(product.getPrice());
                totalAmount = totalAmount.add(product.getPrice().multiply(new BigDecimal(item.getQuantity())));
                // 减库存
                productMapper.reduceStock(product.getId(), item.getQuantity());
            }
        }
        orders.setTotalAmount(totalAmount);
        ordersMapper.insert(orders);
        
        // 保存订单项
        for (OrderItem item : items) {
            item.setOrderId(orders.getId());
        }
        orderItemMapper.batchInsert(items);
        
        // 清空购物车
        cartMapper.deleteByUserId(orders.getUserId());
        
        return orders;
    }

    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
        orderItemMapper.deleteByOrderId(id);
    }

    public void updateById(Orders orders) {
        ordersMapper.updateById(orders);
    }

    public Orders selectById(Integer id) {
        Orders orders = ordersMapper.selectById(id);
        if (orders != null) {
            orders.setOrderItems(orderItemMapper.selectByOrderId(id));
            orders.setLogistics(logisticsMapper.selectByOrderId(id, "normal"));
        }
        return orders;
    }

    public Orders selectByOrderNo(String orderNo) {
        return ordersMapper.selectByOrderNo(orderNo);
    }

    public List<Orders> selectAll(Orders orders) {
        return ordersMapper.selectAll(orders);
    }

    public PageInfo<Orders> selectPage(Orders orders, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectAll(orders);
        for (Orders o : list) {
            o.setOrderItems(orderItemMapper.selectByOrderId(o.getId()));
        }
        return PageInfo.of(list);
    }

    public List<Orders> selectByUserId(Integer userId, String status) {
        List<Orders> list = ordersMapper.selectByUserId(userId, status);
        for (Orders o : list) {
            o.setOrderItems(orderItemMapper.selectByOrderId(o.getId()));
            o.setLogistics(logisticsMapper.selectByOrderId(o.getId(), "normal"));
        }
        return list;
    }

    public void updateStatus(Integer id, String status) {
        ordersMapper.updateStatus(id, status);
    }

    @Transactional
    public void payOrder(Integer id) {
        ordersMapper.updatePayStatus(id);
        // 增加销量
        Orders orders = ordersMapper.selectById(id);
        List<OrderItem> items = orderItemMapper.selectByOrderId(id);
        for (OrderItem item : items) {
            productMapper.addSales(item.getProductId(), item.getQuantity());
        }
    }

    @Transactional
    public void shipOrder(Integer id, Logistics logistics) {
        ordersMapper.updateStatus(id, "已发货");
        logistics.setOrderId(id);
        logistics.setOrderType("normal");
        logisticsMapper.insert(logistics);
    }

    public void confirmReceive(Integer id) {
        ordersMapper.updateStatus(id, "已完成");
    }

    public void cancelOrder(Integer id) {
        ordersMapper.updateStatus(id, "已取消");
        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectByOrderId(id);
        for (OrderItem item : items) {
            productMapper.reduceStock(item.getProductId(), -item.getQuantity());
        }
    }

    // 统计相关
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();
        result.put("todayOrders", ordersMapper.countTodayOrders());
        result.put("todaySales", ordersMapper.sumTodaySales());
        result.put("totalOrders", ordersMapper.countAllOrders());
        result.put("totalSales", ordersMapper.sumAllSales());
        return result;
    }

    public List<Map<String, Object>> getSalesStatistics(Integer days) {
        return ordersMapper.selectSalesStatistics(days);
    }

    public List<Map<String, Object>> getOrderStatusStatistics() {
        return ordersMapper.selectOrderStatusStatistics();
    }

    public PageInfo<Orders> selectByUserPage(Integer userId, String status, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectByUserId(userId, status);
        for (Orders o : list) {
            o.setOrderItems(orderItemMapper.selectByOrderId(o.getId()));
        }
        return PageInfo.of(list);
    }

    public int countByStatus(String status) {
        return ordersMapper.countByStatus(status);
    }
}
