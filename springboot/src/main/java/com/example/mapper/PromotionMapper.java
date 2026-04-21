package com.example.mapper;

import com.example.entity.Promotion;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 促销活动Mapper
 */
public interface PromotionMapper {

    int insert(Promotion promotion);

    int deleteById(Integer id);

    int updateById(Promotion promotion);

    Promotion selectById(Integer id);

    List<Promotion> selectAll(Promotion promotion);

    @Select("select * from promotion where status = 1 and start_time <= now() and end_time >= now() order by create_time desc")
    List<Promotion> selectActivePromotions();
}
