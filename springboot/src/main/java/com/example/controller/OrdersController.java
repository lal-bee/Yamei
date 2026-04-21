package com.example.controller;

import com.example.common.Result;
import com.example.entity.Logistics;
import com.example.entity.OrderItem;
import com.example.entity.Orders;
import com.example.service.OrdersService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 订单Controller
 */
@RestController
@RequestMapping("/orders")
public class OrdersController {

    @Resource
    private OrdersService ordersService;

    private Integer toInt(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return ((Number) obj).intValue();
        return Integer.parseInt(obj.toString());
    }

    @PostMapping("/create")
    public Result createOrder(@RequestBody Map<String, Object> params) {
        Orders orders = new Orders();
        orders.setUserId(toInt(params.get("userId")));
        orders.setAddress((String) params.get("address"));
        orders.setPhone((String) params.get("phone"));
        orders.setReceiver((String) params.get("receiver"));
        orders.setRemark((String) params.get("remark"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itemsData = (List<Map<String, Object>>) params.get("items");
        List<OrderItem> items = itemsData.stream().map(item -> {
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(toInt(item.get("productId")));
            orderItem.setQuantity(toInt(item.get("quantity")));
            orderItem.setSpecification((String) item.get("specification"));
            return orderItem;
        }).toList();
        
        Orders result = ordersService.createOrder(orders, items);
        return Result.success(result);
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        ordersService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Orders orders) {
        ordersService.updateById(orders);
        return Result.success();
    }

    @PutMapping("/updateStatus/{id}")
    public Result updateStatus(@PathVariable Integer id, @RequestParam String status) {
        ordersService.updateStatus(id, status);
        return Result.success();
    }

    @PutMapping("/pay/{id}")
    public Result payOrder(@PathVariable Integer id) {
        ordersService.payOrder(id);
        return Result.success();
    }

    @PutMapping("/ship/{id}")
    public Result shipOrder(@PathVariable Integer id, @RequestBody Logistics logistics) {
        ordersService.shipOrder(id, logistics);
        return Result.success();
    }

    @PutMapping("/confirm/{id}")
    public Result confirmReceive(@PathVariable Integer id) {
        ordersService.confirmReceive(id);
        return Result.success();
    }

    @PutMapping("/cancel/{id}")
    public Result cancelOrder(@PathVariable Integer id) {
        ordersService.cancelOrder(id);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Orders orders = ordersService.selectById(id);
        return Result.success(orders);
    }

    @GetMapping("/selectByOrderNo")
    public Result selectByOrderNo(@RequestParam String orderNo) {
        Orders orders = ordersService.selectByOrderNo(orderNo);
        return Result.success(orders);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Orders orders) {
        List<Orders> list = ordersService.selectAll(orders);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Orders orders,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Orders> page = ordersService.selectPage(orders, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/selectByUserId")
    public Result selectByUserId(@RequestParam Integer userId,
                                 @RequestParam(required = false) String status) {
        List<Orders> list = ordersService.selectByUserId(userId, status);
        return Result.success(list);
    }

    @GetMapping("/statistics")
    public Result getStatistics() {
        Map<String, Object> statistics = ordersService.getStatistics();
        return Result.success(statistics);
    }

    @GetMapping("/salesStatistics")
    public Result getSalesStatistics(@RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> list = ordersService.getSalesStatistics(days);
        return Result.success(list);
    }

    @GetMapping("/statusStatistics")
    public Result getOrderStatusStatistics() {
        List<Map<String, Object>> list = ordersService.getOrderStatusStatistics();
        return Result.success(list);
    }

    @PostMapping("/add")
    public Result addOrder(@RequestBody Map<String, Object> params) {
        Orders orders = new Orders();
        orders.setUserId(toInt(params.get("userId")));
        orders.setReceiver((String) params.get("receiverName"));
        orders.setPhone((String) params.get("receiverPhone"));
        orders.setAddress((String) params.get("receiverAddress"));
        orders.setReceiverName((String) params.get("receiverName"));
        orders.setReceiverPhone((String) params.get("receiverPhone"));
        orders.setReceiverAddress((String) params.get("receiverAddress"));
        orders.setTotalPrice(new java.math.BigDecimal(params.get("totalPrice").toString()));
        orders.setTotalCount(toInt(params.get("totalCount")));
        orders.setRemark((String) params.get("remark"));
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itemsData = (List<Map<String, Object>>) params.get("items");
        List<OrderItem> items = itemsData.stream().map(item -> {
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(toInt(item.get("productId")));
            orderItem.setProductName((String) item.get("productName"));
            orderItem.setProductImage((String) item.get("productImage"));
            orderItem.setPrice(new java.math.BigDecimal(item.get("price").toString()));
            orderItem.setQuantity(toInt(item.get("quantity")));
            orderItem.setSpecification((String) item.get("spec"));
            return orderItem;
        }).toList();
        
        Orders result = ordersService.createOrder(orders, items);
        return Result.success(result.getId());
    }

    @GetMapping("/selectByUser")
    public Result selectByUser(@RequestParam Integer userId,
                               @RequestParam(required = false) String status,
                               @RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Orders> page = ordersService.selectByUserPage(userId, status, pageNum, pageSize);
        return Result.success(page);
    }

    @PutMapping("/updateStatus")
    public Result updateOrderStatus(@RequestBody Map<String, Object> params) {
        Integer id = toInt(params.get("id"));
        String status = (String) params.get("status");
        ordersService.updateStatus(id, status);
        return Result.success();
    }

    @GetMapping("/countPendingShip")
    public Result countPendingShip() {
        int count = ordersService.countByStatus("待发货");
        return Result.success(count);
    }
}
