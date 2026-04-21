package com.example.mapper;

import com.example.entity.Favorite;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 收藏Mapper
 */
public interface FavoriteMapper {

    int insert(Favorite favorite);

    int deleteById(Integer id);

    @Delete("delete from favorite where user_id = #{userId} and product_id = #{productId}")
    int deleteByUserAndProduct(@Param("userId") Integer userId, @Param("productId") Integer productId);

    List<Favorite> selectByUserId(Integer userId);

    @Select("select * from favorite where user_id = #{userId} and product_id = #{productId}")
    Favorite selectByUserAndProduct(@Param("userId") Integer userId, @Param("productId") Integer productId);

    @Select("select count(*) from favorite where user_id = #{userId}")
    int countByUserId(Integer userId);
}
