package com.example.controller;

import com.example.common.Result;
import com.example.entity.Promotion;
import com.example.service.PromotionService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 促销活动Controller
 */
@RestController
@RequestMapping("/promotion")
public class PromotionController {

    @Resource
    private PromotionService promotionService;

    @PostMapping("/add")
    public Result add(@RequestBody Promotion promotion) {
        promotionService.add(promotion);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        promotionService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        promotionService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Promotion promotion) {
        promotionService.updateById(promotion);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Promotion promotion = promotionService.selectById(id);
        return Result.success(promotion);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Promotion promotion) {
        List<Promotion> list = promotionService.selectAll(promotion);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Promotion promotion,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Promotion> page = promotionService.selectPage(promotion, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/active")
    public Result selectActivePromotions() {
        List<Promotion> list = promotionService.selectActivePromotions();
        return Result.success(list);
    }
}
