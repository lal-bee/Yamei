package com.example.service;

import com.example.entity.AfterSale;
import com.example.mapper.AfterSaleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 售后申请Service
 */
@Service
public class AfterSaleService {

    @Resource
    private AfterSaleMapper afterSaleMapper;

    public void add(AfterSale afterSale) {
        afterSale.setStatus("待处理");
        afterSaleMapper.insert(afterSale);
    }

    public void deleteById(Integer id) {
        afterSaleMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            afterSaleMapper.deleteById(id);
        }
    }

    public void updateById(AfterSale afterSale) {
        afterSaleMapper.updateById(afterSale);
    }

    public AfterSale selectById(Integer id) {
        return afterSaleMapper.selectById(id);
    }

    public List<AfterSale> selectAll(AfterSale afterSale) {
        return afterSaleMapper.selectAll(afterSale);
    }

    public PageInfo<AfterSale> selectPage(AfterSale afterSale, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<AfterSale> list = afterSaleMapper.selectAll(afterSale);
        return PageInfo.of(list);
    }

    public List<AfterSale> selectByUserId(Integer userId, String status) {
        return afterSaleMapper.selectByUserId(userId, status);
    }

    public void updateStatus(Integer id, String status, String adminRemark) {
        afterSaleMapper.updateStatus(id, status, adminRemark);
    }

    // 处理售后
    public void process(Integer id, String status, String adminRemark) {
        afterSaleMapper.updateStatus(id, status, adminRemark);
    }

    // 统计
    public int countPending() {
        return afterSaleMapper.countPending();
    }

    public List<Map<String, Object>> getTypeStatistics() {
        return afterSaleMapper.selectTypeStatistics();
    }
}
