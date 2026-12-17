package com.shop.mall.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDTO {
    private Long id;
    private Long categoryId;
    private Long brandId;
    private String name;
    private String slug;
    private String sku;
    private String mainImage;
    private List<String> images;
    private String description;
    private String detail;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private BigDecimal costPrice;
    private Integer stock;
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
    private List<ProductSkuDTO> skuList;
}
