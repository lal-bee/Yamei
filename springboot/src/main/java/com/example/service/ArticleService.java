package com.example.service;

import com.example.entity.Article;
import com.example.mapper.ArticleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文章Service
 */
@Service
public class ArticleService {

    @Resource
    private ArticleMapper articleMapper;

    public void add(Article article) {
        if (article.getStatus() == null) {
            article.setStatus(1);
        }
        if (article.getViews() == null) {
            article.setViews(0);
        }
        articleMapper.insert(article);
    }

    public void deleteById(Integer id) {
        articleMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            articleMapper.deleteById(id);
        }
    }

    public void updateById(Article article) {
        articleMapper.updateById(article);
    }

    public Article selectById(Integer id) {
        Article article = articleMapper.selectById(id);
        if (article != null) {
            articleMapper.addViews(id); // 增加浏览量
        }
        return article;
    }

    public Article selectByIdNoView(Integer id) {
        return articleMapper.selectById(id);
    }

    public List<Article> selectAll(Article article) {
        return articleMapper.selectAll(article);
    }

    public PageInfo<Article> selectPage(Article article, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Article> list = articleMapper.selectAll(article);
        return PageInfo.of(list);
    }

    public List<Article> selectByCategoryId(Integer categoryId) {
        return articleMapper.selectByCategoryId(categoryId);
    }
}
