package com.example.controller;

import com.example.common.Result;
import com.example.entity.ArticleCategory;
import com.example.service.ArticleCategoryService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章分类Controller
 */
@RestController
@RequestMapping("/articleCategory")
public class ArticleCategoryController {

    @Resource
    private ArticleCategoryService articleCategoryService;

    @PostMapping("/add")
    public Result add(@RequestBody ArticleCategory articleCategory) {
        articleCategoryService.add(articleCategory);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        articleCategoryService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        articleCategoryService.deleteBatch(ids);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody ArticleCategory articleCategory) {
        articleCategoryService.updateById(articleCategory);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        ArticleCategory articleCategory = articleCategoryService.selectById(id);
        return Result.success(articleCategory);
    }

    @GetMapping("/selectAll")
    public Result selectAll(ArticleCategory articleCategory) {
        List<ArticleCategory> list = articleCategoryService.selectAll(articleCategory);
        return Result.success(list);
    }

    @GetMapping("/selectAllEnabled")
    public Result selectAllEnabled() {
        List<ArticleCategory> list = articleCategoryService.selectAllEnabled();
        return Result.success(list);
    }

    @GetMapping("/selectPage")
    public Result selectPage(ArticleCategory articleCategory,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<ArticleCategory> page = articleCategoryService.selectPage(articleCategory, pageNum, pageSize);
        return Result.success(page);
    }
}
