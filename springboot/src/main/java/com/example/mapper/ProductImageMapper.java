package com.example.mapper;

import com.example.entity.ProductImage;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 商品图片Mapper
 */
public interface ProductImageMapper {

    int insert(ProductImage productImage);

    int deleteById(Integer id);

    @Delete("delete from product_image where product_id = #{productId}")
    int deleteByProductId(Integer productId);

    @Select("select * from product_image where product_id = #{productId} order by sort_order asc")
    List<ProductImage> selectByProductId(Integer productId);

    int batchInsert(List<ProductImage> images);
}
