package com.example.service;

import com.example.entity.Product;
import com.example.entity.ProductImage;
import com.example.mapper.ProductImageMapper;
import com.example.mapper.ProductMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品Service
 */
@Service
public class ProductService {

    @Resource
    private ProductMapper productMapper;

    @Resource
    private ProductImageMapper productImageMapper;

    @Transactional
    public void add(Product product) {
        if (product.getStatus() == null) {
            product.setStatus(1);
        }
        if (product.getSales() == null) {
            product.setSales(0);
        }
        productMapper.insert(product);
        // 保存商品图片
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            for (int i = 0; i < product.getImages().size(); i++) {
                ProductImage image = product.getImages().get(i);
                image.setProductId(product.getId());
                image.setSortOrder(i);
            }
            productImageMapper.batchInsert(product.getImages());
        }
    }

    @Transactional
    public void deleteById(Integer id) {
        productMapper.deleteById(id);
        productImageMapper.deleteByProductId(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            deleteById(id);
        }
    }

    @Transactional
    public void updateById(Product product) {
        productMapper.updateById(product);
        // 更新商品图片
        if (product.getImages() != null) {
            productImageMapper.deleteByProductId(product.getId());
            if (!product.getImages().isEmpty()) {
                for (int i = 0; i < product.getImages().size(); i++) {
                    ProductImage image = product.getImages().get(i);
                    image.setProductId(product.getId());
                    image.setSortOrder(i);
                }
                productImageMapper.batchInsert(product.getImages());
            }
        }
    }

    public Product selectById(Integer id) {
        Product product = productMapper.selectById(id);
        if (product != null) {
            product.setImages(productImageMapper.selectByProductId(id));
        }
        return product;
    }

    public List<Product> selectAll(Product product) {
        return productMapper.selectAll(product);
    }

    public PageInfo<Product> selectPage(Product product, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.selectAll(product);
        return PageInfo.of(list);
    }

    public void updateStatus(Integer id, Integer status) {
        productMapper.updateStatus(id, status);
    }

    public List<Product> selectHotProducts(Integer limit) {
        return productMapper.selectHotProducts(limit);
    }

    public List<Product> searchProducts(String keyword) {
        return productMapper.selectByKeyword(keyword);
    }

    public List<Product> selectByCategory(Integer categoryId) {
        return productMapper.selectByCategoryId(categoryId);
    }
}
