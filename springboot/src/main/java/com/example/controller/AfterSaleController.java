package com.example.controller;

import com.example.common.Result;
import com.example.entity.AfterSale;
import com.example.service.AfterSaleService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 售后申请Controller
 */
@RestController
@RequestMapping("/afterSale")
public class AfterSaleController {

    @Resource
    private AfterSaleService afterSaleService;

    @PostMapping("/add")
    public Result add(@RequestBody AfterSale afterSale) {
        afterSaleService.add(afterSale);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        afterSaleService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        afterSaleService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody AfterSale afterSale) {
        afterSaleService.updateById(afterSale);
        return Result.success();
    }

    @PutMapping("/process/{id}")
    public Result process(@PathVariable Integer id, @RequestBody Map<String, String> params) {
        afterSaleService.process(id, params.get("status"), params.get("adminRemark"));
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        AfterSale afterSale = afterSaleService.selectById(id);
        return Result.success(afterSale);
    }

    @GetMapping("/selectAll")
    public Result selectAll(AfterSale afterSale) {
        List<AfterSale> list = afterSaleService.selectAll(afterSale);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(AfterSale afterSale,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<AfterSale> page = afterSaleService.selectPage(afterSale, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/selectByUserId")
    public Result selectByUserId(@RequestParam Integer userId,
                                 @RequestParam(required = false) String status) {
        List<AfterSale> list = afterSaleService.selectByUserId(userId, status);
        return Result.success(list);
    }

    @GetMapping("/selectByUser")
    public Result selectByUser(@RequestParam Integer userId) {
        List<AfterSale> list = afterSaleService.selectByUserId(userId, null);
        return Result.success(list);
    }

    @GetMapping("/countPending")
    public Result countPending() {
        int count = afterSaleService.countPending();
        return Result.success(count);
    }

    @GetMapping("/typeStatistics")
    public Result getTypeStatistics() {
        List<Map<String, Object>> list = afterSaleService.getTypeStatistics();
        return Result.success(list);
    }
}
