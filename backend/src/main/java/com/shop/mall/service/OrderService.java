package com.shop.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.dto.CartDTO;
import com.shop.mall.dto.OrderDTO;
import com.shop.mall.entity.Cart;
import com.shop.mall.entity.Order;
import com.shop.mall.entity.OrderItem;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {
    Cart addToCart(CartDTO cartDTO);
    Cart updateCartItem(Long cartId, Integer quantity);
    void removeFromCart(Long cartId);
    void clearCart();
    List<Cart> getCartList();
    void selectCartItem(Long cartId, Boolean selected);
    void selectAllCartItems(Boolean selected);
    BigDecimal getCartTotalAmount();
    
    Order createOrder(OrderDTO orderDTO);
    Order getOrderById(Long id);
    Order getOrderByOrderNo(String orderNo);
    Page<Order> getUserOrderPage(int page, int size, Integer status);
    Page<Order> getAllOrderPage(int page, int size, Integer status, String keyword);
    void cancelOrder(Long orderId);
    void payOrder(Long orderId, Integer paymentType);
    void shipOrder(Long orderId, String company, String trackingNo);
    void receiveOrder(Long orderId);
    Order updateOrderStatus(Long orderId, Integer status);
    void deleteOrder(Long orderId);
    
    BigDecimal calculateOrderAmount(List<Long> cartIds, Long couponId);
    boolean checkStock(Long productId, Long skuId, Integer quantity);
    void decreaseStock(Long productId, Long skuId, Integer quantity);
}
