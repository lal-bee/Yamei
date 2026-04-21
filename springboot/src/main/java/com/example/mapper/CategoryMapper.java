package com.example.mapper;

import com.example.entity.Category;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品分类Mapper
 */
public interface CategoryMapper {

    int insert(Category category);

    int deleteById(Integer id);

    int updateById(Category category);

    Category selectById(Integer id);

    List<Category> selectAll(Category category);

    @Select("select * from category where status = 1 order by sort_order asc")
    List<Category> selectAllEnabled();
}
