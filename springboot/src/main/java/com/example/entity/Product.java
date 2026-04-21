package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 商品
 */
@Data
public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer categoryId;
    private String name;
    private String description;
    private String material;
    private String specification;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private String coverImage;
    private Integer status;
    private Integer sales;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    // 关联字段
    private String categoryName;
    private List<ProductImage> images;
}
