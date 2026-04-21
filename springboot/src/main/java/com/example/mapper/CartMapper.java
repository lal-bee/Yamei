package com.example.mapper;

import com.example.entity.Cart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 购物车Mapper
 */
public interface CartMapper {

    int insert(Cart cart);

    int deleteById(Integer id);

    @Delete("delete from cart where user_id = #{userId}")
    int deleteByUserId(Integer userId);

    @Delete("delete from cart where user_id = #{userId} and product_id = #{productId}")
    int deleteByUserAndProduct(@Param("userId") Integer userId, @Param("productId") Integer productId);

    int updateById(Cart cart);

    @Update("update cart set quantity = quantity + #{quantity} where user_id = #{userId} and product_id = #{productId}")
    int addQuantity(@Param("userId") Integer userId, @Param("productId") Integer productId, @Param("quantity") Integer quantity);

    Cart selectById(Integer id);

    @Select("select * from cart where user_id = #{userId} and product_id = #{productId}")
    Cart selectByUserAndProduct(@Param("userId") Integer userId, @Param("productId") Integer productId);

    List<Cart> selectByUserId(Integer userId);

    @Select("select count(*) from cart where user_id = #{userId}")
    int countByUserId(Integer userId);

    List<Cart> selectByIds(@Param("ids") String[] ids);
}
