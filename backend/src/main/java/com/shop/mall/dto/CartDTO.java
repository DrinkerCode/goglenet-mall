package com.shop.mall.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartDTO {
    private Long productId;
    private Long skuId;
    private Integer quantity;
}

@Data
class CartItemVO {
    private Long cartId;
    private Long productId;
    private Long skuId;
    private String productName;
    private String productImage;
    private String skuName;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
    private Integer stock;
    private Boolean selected;
}
