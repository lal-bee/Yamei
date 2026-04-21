package com.example.service;

import cn.hutool.core.util.IdUtil;
import com.example.entity.CustomOrder;
import com.example.entity.Logistics;
import com.example.mapper.CustomOrderMapper;
import com.example.mapper.LogisticsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 定制订单Service
 */
@Service
public class CustomOrderService {

    @Resource
    private CustomOrderMapper customOrderMapper;

    @Resource
    private LogisticsMapper logisticsMapper;

    public void add(CustomOrder customOrder) {
        customOrder.setOrderNo("DZ" + IdUtil.getSnowflakeNextIdStr());
        customOrder.setStatus("待审核");
        customOrderMapper.insert(customOrder);
    }

    public void deleteById(Integer id) {
        customOrderMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            customOrderMapper.deleteById(id);
        }
    }

    public void updateById(CustomOrder customOrder) {
        customOrderMapper.updateById(customOrder);
    }

    public CustomOrder selectById(Integer id) {
        return customOrderMapper.selectById(id);
    }

    public CustomOrder selectByOrderNo(String orderNo) {
        return customOrderMapper.selectByOrderNo(orderNo);
    }

    public List<CustomOrder> selectAll(CustomOrder customOrder) {
        return customOrderMapper.selectAll(customOrder);
    }

    public PageInfo<CustomOrder> selectPage(CustomOrder customOrder, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<CustomOrder> list = customOrderMapper.selectAll(customOrder);
        return PageInfo.of(list);
    }

    public List<CustomOrder> selectByUserId(Integer userId, String status) {
        return customOrderMapper.selectByUserId(userId, status);
    }

    public void updateStatus(Integer id, String status) {
        customOrderMapper.updateStatus(id, status);
    }

    // 审核通过
    public void approve(Integer id, CustomOrder customOrder) {
        customOrder.setId(id);
        customOrder.setStatus("审核通过");
        customOrderMapper.updateById(customOrder);
    }

    // 拒绝
    public void reject(Integer id, String adminRemark) {
        CustomOrder customOrder = new CustomOrder();
        customOrder.setId(id);
        customOrder.setStatus("已拒绝");
        customOrder.setAdminRemark(adminRemark);
        customOrderMapper.updateById(customOrder);
    }

    // 更新进度
    public void updateProgress(Integer id, String status, String adminRemark) {
        CustomOrder customOrder = new CustomOrder();
        customOrder.setId(id);
        customOrder.setStatus(status);
        customOrder.setAdminRemark(adminRemark);
        customOrderMapper.updateById(customOrder);
    }

    // 发货
    @Transactional
    public void ship(Integer id, Logistics logistics) {
        customOrderMapper.updateStatus(id, "已发货");
        logistics.setOrderId(id);
        logistics.setOrderType("custom");
        logisticsMapper.insert(logistics);
    }

    // 获取物流信息
    public Logistics getLogistics(Integer orderId) {
        return logisticsMapper.selectByOrderId(orderId, "custom");
    }

    // 统计待处理数量
    public int countPending() {
        return customOrderMapper.countByStatus("待审核");
    }
}
