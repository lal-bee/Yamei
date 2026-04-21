package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 定制订单
 */
@Data
public class CustomOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private String orderNo;
    private Integer userId;
    private String material;
    private String size;
    private String style;
    private String description;
    private String images;
    private String status;
    private BigDecimal price;
    private String adminRemark;
    private String address;
    private String phone;
    private String receiver;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    // 关联字段
    private String userName;
}
