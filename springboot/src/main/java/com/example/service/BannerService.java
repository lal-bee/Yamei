package com.example.service;

import com.example.entity.Banner;
import com.example.mapper.BannerMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轮播图Service
 */
@Service
public class BannerService {

    @Resource
    private BannerMapper bannerMapper;

    public void add(Banner banner) {
        if (banner.getSortOrder() == null) {
            banner.setSortOrder(0);
        }
        if (banner.getStatus() == null) {
            banner.setStatus(1);
        }
        bannerMapper.insert(banner);
    }

    public void deleteById(Integer id) {
        bannerMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            bannerMapper.deleteById(id);
        }
    }

    public void updateById(Banner banner) {
        bannerMapper.updateById(banner);
    }

    public Banner selectById(Integer id) {
        return bannerMapper.selectById(id);
    }

    public List<Banner> selectAll(Banner banner) {
        return bannerMapper.selectAll(banner);
    }

    public List<Banner> selectAllEnabled() {
        return bannerMapper.selectAllEnabled();
    }

    public PageInfo<Banner> selectPage(Banner banner, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Banner> list = bannerMapper.selectAll(banner);
        return PageInfo.of(list);
    }
}
