package com.shop.mall.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderDTO {
    private List<Long> cartIds;
    private Long addressId;
    private Long couponId;
    private String userNote;
    private Integer paymentType;
    
    private String receiverName;
    private String receiverPhone;
    private String receiverProvince;
    private String receiverCity;
    private String receiverDistrict;
    private String receiverAddress;
}

@Data
class OrderVO {
    private Long id;
    private String orderNo;
    private BigDecimal totalAmount;
    private BigDecimal payAmount;
    private BigDecimal freightAmount;
    private BigDecimal discountAmount;
    private Integer status;
    private Integer paymentType;
    private String paymentTime;
    private String deliveryCompany;
    private String deliveryNo;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String userNote;
    private String createTime;
    private List<OrderItemVO> orderItems;
}

@Data
class OrderItemVO {
    private Long id;
    private Long productId;
    private String productName;
    private String productImage;
    private String skuName;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal totalAmount;
}
