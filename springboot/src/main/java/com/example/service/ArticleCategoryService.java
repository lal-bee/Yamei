package com.example.service;

import com.example.entity.ArticleCategory;
import com.example.mapper.ArticleCategoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文章分类Service
 */
@Service
public class ArticleCategoryService {

    @Resource
    private ArticleCategoryMapper articleCategoryMapper;

    public void add(ArticleCategory articleCategory) {
        if (articleCategory.getSortOrder() == null) {
            articleCategory.setSortOrder(0);
        }
        if (articleCategory.getStatus() == null) {
            articleCategory.setStatus(1);
        }
        articleCategoryMapper.insert(articleCategory);
    }

    public void deleteById(Integer id) {
        articleCategoryMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            articleCategoryMapper.deleteById(id);
        }
    }

    public void updateById(ArticleCategory articleCategory) {
        articleCategoryMapper.updateById(articleCategory);
    }

    public ArticleCategory selectById(Integer id) {
        return articleCategoryMapper.selectById(id);
    }

    public List<ArticleCategory> selectAll(ArticleCategory articleCategory) {
        return articleCategoryMapper.selectAll(articleCategory);
    }

    public List<ArticleCategory> selectAllEnabled() {
        return articleCategoryMapper.selectAllEnabled();
    }

    public PageInfo<ArticleCategory> selectPage(ArticleCategory articleCategory, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ArticleCategory> list = articleCategoryMapper.selectAll(articleCategory);
        return PageInfo.of(list);
    }
}
