package com.example.service;

import com.example.entity.Logistics;
import com.example.mapper.LogisticsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 物流信息Service
 */
@Service
public class LogisticsService {

    @Resource
    private LogisticsMapper logisticsMapper;

    public void add(Logistics logistics) {
        logisticsMapper.insert(logistics);
    }

    public void deleteById(Integer id) {
        logisticsMapper.deleteById(id);
    }

    public void updateById(Logistics logistics) {
        logisticsMapper.updateById(logistics);
    }

    public Logistics selectById(Integer id) {
        return logisticsMapper.selectById(id);
    }

    public Logistics selectByOrderId(Integer orderId, String orderType) {
        return logisticsMapper.selectByOrderId(orderId, orderType);
    }

    public List<Logistics> selectAll(Logistics logistics) {
        return logisticsMapper.selectAll(logistics);
    }

    public PageInfo<Logistics> selectPage(Logistics logistics, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Logistics> list = logisticsMapper.selectAll(logistics);
        return PageInfo.of(list);
    }
}
