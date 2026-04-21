package com.example.controller;

import com.example.common.Result;
import com.example.entity.Product;
import com.example.service.ProductService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品Controller
 */
@RestController
@RequestMapping("/product")
public class ProductController {

    @Resource
    private ProductService productService;

    @PostMapping("/add")
    public Result add(@RequestBody Product product) {
        productService.add(product);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        productService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        productService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Product product) {
        productService.updateById(product);
        return Result.success();
    }

    @PutMapping("/updateStatus/{id}")
    public Result updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        productService.updateStatus(id, status);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Product product = productService.selectById(id);
        return Result.success(product);
    }

    @GetMapping("/selectAll")
    public Result selectAll(Product product) {
        List<Product> list = productService.selectAll(product);
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(Product product,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Product> page = productService.selectPage(product, pageNum, pageSize);
        return Result.success(page);
    }

    @GetMapping("/hot")
    public Result selectHotProducts(@RequestParam(defaultValue = "10") Integer limit) {
        List<Product> list = productService.selectHotProducts(limit);
        return Result.success(list);
    }

    @GetMapping("/search")
    public Result searchProducts(@RequestParam String keyword) {
        List<Product> list = productService.searchProducts(keyword);
        return Result.success(list);
    }

    @GetMapping("/selectByCategory")
    public Result selectByCategory(@RequestParam Integer categoryId) {
        List<Product> list = productService.selectByCategory(categoryId);
        return Result.success(list);
    }
}
