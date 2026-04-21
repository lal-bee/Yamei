package com.example.mapper;

import com.example.entity.ArticleCategory;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文章分类Mapper
 */
public interface ArticleCategoryMapper {

    int insert(ArticleCategory articleCategory);

    int deleteById(Integer id);

    int updateById(ArticleCategory articleCategory);

    ArticleCategory selectById(Integer id);

    List<ArticleCategory> selectAll(ArticleCategory articleCategory);

    @Select("select * from article_category where status = 1 order by sort_order asc")
    List<ArticleCategory> selectAllEnabled();
}
