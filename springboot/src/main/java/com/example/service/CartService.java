package com.example.service;

import com.example.entity.Cart;
import com.example.mapper.CartMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 购物车Service
 */
@Service
public class CartService {

    @Resource
    private CartMapper cartMapper;

    public void add(Cart cart) {
        // 检查是否已存在
        Cart exist = cartMapper.selectByUserAndProduct(cart.getUserId(), cart.getProductId());
        if (exist != null) {
            // 已存在则增加数量
            cartMapper.addQuantity(cart.getUserId(), cart.getProductId(), cart.getQuantity());
        } else {
            if (cart.getQuantity() == null) {
                cart.setQuantity(1);
            }
            cartMapper.insert(cart);
        }
    }

    public void deleteById(Integer id) {
        cartMapper.deleteById(id);
    }

    public void deleteByUserId(Integer userId) {
        cartMapper.deleteByUserId(userId);
    }

    public void deleteByUserAndProduct(Integer userId, Integer productId) {
        cartMapper.deleteByUserAndProduct(userId, productId);
    }

    public void updateById(Cart cart) {
        cartMapper.updateById(cart);
    }

    public void updateQuantity(Integer id, Integer quantity) {
        Cart cart = new Cart();
        cart.setId(id);
        cart.setQuantity(quantity);
        cartMapper.updateById(cart);
    }

    public Cart selectById(Integer id) {
        return cartMapper.selectById(id);
    }

    public List<Cart> selectByUserId(Integer userId) {
        return cartMapper.selectByUserId(userId);
    }

    public int countByUserId(Integer userId) {
        return cartMapper.countByUserId(userId);
    }

    public List<Cart> selectByIds(String ids) {
        String[] idArr = ids.split(",");
        return cartMapper.selectByIds(idArr);
    }

    public void deleteByIds(String ids) {
        String[] idArr = ids.split(",");
        for (String id : idArr) {
            cartMapper.deleteById(Integer.parseInt(id.trim()));
        }
    }
}
