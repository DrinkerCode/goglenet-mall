package com.shop.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private Long brandId;
    private String name;
    private String slug;
    private String sku;
    private String mainImage;
    private String images;
    private String description;
    private String detail;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private BigDecimal costPrice;
    private Integer stock;
    private Integer sales;
    private String unit;
    private BigDecimal weight;
    private Integer sort;
    private Integer status;
    private Integer isNew;
    private Integer isHot;
    private Integer isRecommend;
    private String seoTitle;
    private String seoKeywords;
    private String seoDescription;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableField(exist = false)
    private Category category;
    @TableField(exist = false)
    private Brand brand;
    @TableField(exist = false)
    private java.util.List<ProductSku> skuList;
}
