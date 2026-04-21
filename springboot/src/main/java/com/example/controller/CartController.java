package com.example.controller;

import com.example.common.Result;
import com.example.entity.Cart;
import com.example.service.CartService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 购物车Controller
 */
@RestController
@RequestMapping("/cart")
public class CartController {

    @Resource
    private CartService cartService;

    @PostMapping("/add")
    public Result add(@RequestBody Cart cart) {
        cartService.add(cart);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        cartService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/clear")
    public Result clear(@RequestParam Integer userId) {
        cartService.deleteByUserId(userId);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Cart cart) {
        cartService.updateById(cart);
        return Result.success();
    }

    @PutMapping("/updateQuantity/{id}")
    public Result updateQuantity(@PathVariable Integer id, @RequestParam Integer quantity) {
        cartService.updateQuantity(id, quantity);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Cart cart = cartService.selectById(id);
        return Result.success(cart);
    }

    @GetMapping("/selectByUserId")
    public Result selectByUserId(@RequestParam Integer userId) {
        List<Cart> list = cartService.selectByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/count")
    public Result count(@RequestParam Integer userId) {
        int count = cartService.countByUserId(userId);
        return Result.success(count);
    }

    @GetMapping("/selectByIds")
    public Result selectByIds(@RequestParam String ids) {
        List<Cart> list = cartService.selectByIds(ids);
        return Result.success(list);
    }

    @DeleteMapping("/deleteByIds")
    public Result deleteByIds(@RequestBody Map<String, String> params) {
        String ids = params.get("ids");
        cartService.deleteByIds(ids);
        return Result.success();
    }

    @GetMapping("/selectByUser")
    public Result selectByUser(@RequestParam Integer userId) {
        List<Cart> list = cartService.selectByUserId(userId);
        return Result.success(list);
    }
}
