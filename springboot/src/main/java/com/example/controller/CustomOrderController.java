package com.example.controller;

import com.example.common.Result;
import com.example.entity.CustomOrder;
import com.example.entity.Logistics;
import com.example.service.CustomOrderService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 定制订单Controller
 */
@RestController
@RequestMapping("/customOrder")
public class CustomOrderController {

    @Resource
    private CustomOrderService customOrderService;

    @PostMapping("/add")
    public Result add(@RequestBody CustomOrder customOrder) {
        customOrderService.add(customOrder);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        customOrderService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        customOrderService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody CustomOrder customOrder) {
        customOrderService.updateById(customOrder);
        return Result.success();
    }

    @PutMapping("/updateStatus/{id}")
    public Result updateStatus(@PathVariable Integer id, @RequestParam String status) {
        customOrderService.updateStatus(id, status);
        return Result.success();
    }

    @PutMapping("/approve/{id}")
    public Result approve(@PathVariable Integer id, @RequestBody CustomOrder customOrder) {
        customOrderService.approve(id, customOrder);
        return Result.success();
    }

    @PutMapping("/reject/{id}")
    public Result reject(@PathVariable Integer id, @RequestBody Map<String, String> params) {
        customOrderService.reject(id, params.get("adminRemark"));
        return Result.success();
    }

    @PutMapping("/progress/{id}")
    public Result updateProgress(@PathVariable Integer id, @RequestBody Map<String, String> params) {
        customOrderService.updateProgress(id, params.get("status"), params.get("adminRemark"));
        return Result.success();
    }

    @PutMapping("/ship/{id}")
    public Result ship(@PathVariable Integer id, @RequestBody Logistics logistics) {
        customOrderService.ship(id, logistics);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        CustomOrder customOrder = customOrderService.selectById(id);
        return Result.success(customOrder);
    }

    @GetMapping("/selectByOrderNo")
    public Result selectByOrderNo(@RequestParam String orderNo) {
        CustomOrder customOrder = customOrderService.selectByOrderNo(orderNo);
        return Result.success(customOrder);
    }

    @GetMapping("/selectAll")
    public Result selectAll(CustomOrder customOrder) {
        List<CustomOrder> list = customOrderService.selectAll(customOrder);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(CustomOrder customOrder,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<CustomOrder> page = customOrderService.selectPage(customOrder, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/selectByUserId")
    public Result selectByUserId(@RequestParam Integer userId,
                                 @RequestParam(required = false) String status) {
        List<CustomOrder> list = customOrderService.selectByUserId(userId, status);
        return Result.success(list);
    }

    @GetMapping("/selectByUser")
    public Result selectByUser(@RequestParam Integer userId,
                               @RequestParam(required = false) String status) {
        List<CustomOrder> list = customOrderService.selectByUserId(userId, status);
        return Result.success(list);
    }

    @GetMapping("/countPending")
    public Result countPending() {
        int count = customOrderService.countPending();
        return Result.success(count);
    }

    @GetMapping("/logistics/{id}")
    public Result getLogistics(@PathVariable Integer id) {
        Logistics logistics = customOrderService.getLogistics(id);
        return Result.success(logistics);
    }
}
