package com.example.mapper;

import com.example.entity.Article;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 文章Mapper
 */
public interface ArticleMapper {

    int insert(Article article);

    int deleteById(Integer id);

    int updateById(Article article);

    Article selectById(Integer id);

    List<Article> selectAll(Article article);

    List<Article> selectByCategoryId(@Param("categoryId") Integer categoryId);

    @Update("update article set views = views + 1 where id = #{id}")
    int addViews(Integer id);
}
