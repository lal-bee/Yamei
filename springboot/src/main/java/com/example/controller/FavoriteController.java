package com.example.controller;

import com.example.common.Result;
import com.example.entity.Favorite;
import com.example.service.FavoriteService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 收藏Controller
 */
@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Resource
    private FavoriteService favoriteService;

    @PostMapping("/add")
    public Result add(@RequestBody Favorite favorite) {
        favoriteService.add(favorite);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        favoriteService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/cancel")
    public Result cancel(@RequestBody Map<String, Integer> params) {
        Integer userId = params.get("userId");
        Integer productId = params.get("productId");
        favoriteService.deleteByUserAndProduct(userId, productId);
        return Result.success();
    }

    @GetMapping("/selectByUserId")
    public Result selectByUserId(@RequestParam Integer userId) {
        List<Favorite> list = favoriteService.selectByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam Integer userId,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Favorite> page = favoriteService.selectPage(userId, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/isFavorite")
    public Result isFavorite(@RequestParam Integer userId, @RequestParam Integer productId) {
        boolean result = favoriteService.isFavorite(userId, productId);
        return Result.success(result);
    }

    @GetMapping("/count")
    public Result count(@RequestParam Integer userId) {
        int count = favoriteService.countByUserId(userId);
        return Result.success(count);
    }
}
