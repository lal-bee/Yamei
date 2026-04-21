package com.example.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 文章
 */
@Data
public class Article implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private Integer categoryId;
    private String title;
    private String content;
    private String coverImage;
    private Integer views;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    // 关联字段
    private String categoryName;
}
