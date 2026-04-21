package com.example.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 商品图片
 */
@Data
public class ProductImage implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer productId;
    private String imageUrl;
    private Integer sortOrder;
}
