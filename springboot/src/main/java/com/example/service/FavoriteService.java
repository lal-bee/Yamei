package com.example.service;

import com.example.entity.Favorite;
import com.example.mapper.FavoriteMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 收藏Service
 */
@Service
public class FavoriteService {

    @Resource
    private FavoriteMapper favoriteMapper;

    public void add(Favorite favorite) {
        // 检查是否已收藏
        Favorite exist = favoriteMapper.selectByUserAndProduct(favorite.getUserId(), favorite.getProductId());
        if (exist == null) {
            favoriteMapper.insert(favorite);
        }
    }

    public void deleteById(Integer id) {
        favoriteMapper.deleteById(id);
    }

    public void deleteByUserAndProduct(Integer userId, Integer productId) {
        favoriteMapper.deleteByUserAndProduct(userId, productId);
    }

    public List<Favorite> selectByUserId(Integer userId) {
        return favoriteMapper.selectByUserId(userId);
    }

    public PageInfo<Favorite> selectPage(Integer userId, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Favorite> list = favoriteMapper.selectByUserId(userId);
        return PageInfo.of(list);
    }

    public boolean isFavorite(Integer userId, Integer productId) {
        return favoriteMapper.selectByUserAndProduct(userId, productId) != null;
    }

    public int countByUserId(Integer userId) {
        return favoriteMapper.countByUserId(userId);
    }
}
