package com.example.mapper;

import com.example.entity.AfterSale;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 售后申请Mapper
 */
public interface AfterSaleMapper {

    int insert(AfterSale afterSale);

    int deleteById(Integer id);

    int updateById(AfterSale afterSale);

    AfterSale selectById(Integer id);

    List<AfterSale> selectAll(AfterSale afterSale);

    List<AfterSale> selectByUserId(@Param("userId") Integer userId, @Param("status") String status);

    @Update("update after_sale set status = #{status}, admin_remark = #{adminRemark} where id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") String status, @Param("adminRemark") String adminRemark);

    // 统计
    @Select("select count(*) from after_sale where status = '待处理'")
    int countPending();

    List<Map<String, Object>> selectTypeStatistics();
}
