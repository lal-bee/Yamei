package com.example.mapper;

import com.example.entity.Banner;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 轮播图Mapper
 */
public interface BannerMapper {

    int insert(Banner banner);

    int deleteById(Integer id);

    int updateById(Banner banner);

    Banner selectById(Integer id);

    List<Banner> selectAll(Banner banner);

    @Select("select * from banner where status = 1 order by sort_order asc")
    List<Banner> selectAllEnabled();
}
