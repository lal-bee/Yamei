package com.example.mapper;

import com.example.entity.Product;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 商品Mapper
 */
public interface ProductMapper {

    int insert(Product product);

    int deleteById(Integer id);

    int updateById(Product product);

    Product selectById(Integer id);

    List<Product> selectAll(Product product);

    @Update("update product set status = #{status} where id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Update("update product set sales = sales + #{count} where id = #{id}")
    int addSales(@Param("id") Integer id, @Param("count") Integer count);

    @Update("update product set stock = stock - #{count} where id = #{id} and stock >= #{count}")
    int reduceStock(@Param("id") Integer id, @Param("count") Integer count);

    @Select("select * from product where status = 1 order by sales desc limit #{limit}")
    List<Product> selectHotProducts(@Param("limit") Integer limit);

    List<Product> selectByKeyword(@Param("keyword") String keyword);

    @Select("select * from product where category_id = #{categoryId} and status = 1 order by id desc")
    List<Product> selectByCategoryId(@Param("categoryId") Integer categoryId);
}
