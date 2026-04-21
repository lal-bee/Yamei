package com.example.service;

import com.example.entity.Promotion;
import com.example.mapper.PromotionMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 促销活动Service
 */
@Service
public class PromotionService {

    @Resource
    private PromotionMapper promotionMapper;

    public void add(Promotion promotion) {
        if (promotion.getStatus() == null) {
            promotion.setStatus(1);
        }
        promotionMapper.insert(promotion);
    }

    public void deleteById(Integer id) {
        promotionMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            promotionMapper.deleteById(id);
        }
    }

    public void updateById(Promotion promotion) {
        promotionMapper.updateById(promotion);
    }

    public Promotion selectById(Integer id) {
        return promotionMapper.selectById(id);
    }

    public List<Promotion> selectAll(Promotion promotion) {
        return promotionMapper.selectAll(promotion);
    }

    public PageInfo<Promotion> selectPage(Promotion promotion, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Promotion> list = promotionMapper.selectAll(promotion);
        return PageInfo.of(list);
    }

    public List<Promotion> selectActivePromotions() {
        return promotionMapper.selectActivePromotions();
    }
}
