package com.example.controller;

import com.example.common.Result;
import com.example.entity.Logistics;
import com.example.service.LogisticsService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 物流信息Controller
 */
@RestController
@RequestMapping("/logistics")
public class LogisticsController {

    @Resource
    private LogisticsService logisticsService;

    @PostMapping("/add")
    public Result add(@RequestBody Logistics logistics) {
        logisticsService.add(logistics);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        logisticsService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Logistics logistics) {
        logisticsService.updateById(logistics);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Logistics logistics = logisticsService.selectById(id);
        return Result.success(logistics);
    }

    @GetMapping("/selectByOrderId")
    public Result selectByOrderId(@RequestParam Integer orderId,
                                  @RequestParam(defaultValue = "normal") String orderType) {
        Logistics logistics = logisticsService.selectByOrderId(orderId, orderType);
        return Result.success(logistics);
    }

    @GetMapping("/selectByOrder/{orderId}")
    public Result selectByOrder(@PathVariable Integer orderId) {
        Logistics logistics = logisticsService.selectByOrderId(orderId, "normal");
        return Result.success(logistics);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Logistics logistics) {
        List<Logistics> list = logisticsService.selectAll(logistics);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Logistics logistics,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Logistics> page = logisticsService.selectPage(logistics, pageNum, pageSize);
        return Result.success(page);
    }
}
