package com.shop.mall.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductSkuDTO {
    private Long id;
    private String skuCode;
    private String name;
    private String specs;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private String image;
    private BigDecimal weight;
    private Integer status;
}
