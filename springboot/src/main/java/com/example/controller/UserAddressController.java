package com.example.controller;

import com.example.common.Result;
import com.example.entity.UserAddress;
import com.example.service.UserAddressService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户收货地址Controller
 */
@RestController
@RequestMapping("/user/address")
public class UserAddressController {

    @Resource
    private UserAddressService userAddressService;

    @PostMapping("/add")
    public Result add(@RequestBody UserAddress address) {
        userAddressService.add(address);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        userAddressService.deleteById(id);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody UserAddress address) {
        userAddressService.updateById(address);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        UserAddress address = userAddressService.selectById(id);
        return Result.success(address);
    }

    @GetMapping("/list")
    public Result list(@RequestParam Integer userId) {
        List<UserAddress> list = userAddressService.selectByUserId(userId);
        return Result.success(list);
    }

    @PutMapping("/setDefault/{id}")
    public Result setDefault(@PathVariable Integer id, @RequestParam Integer userId) {
        userAddressService.setDefault(id, userId);
        return Result.success();
    }

    @GetMapping("/default")
    public Result getDefault(@RequestParam Integer userId) {
        UserAddress address = userAddressService.selectDefaultByUserId(userId);
        return Result.success(address);
    }
}
