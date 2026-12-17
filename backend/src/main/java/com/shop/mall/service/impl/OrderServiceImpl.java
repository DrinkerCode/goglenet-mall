package com.shop.mall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.common.ResultCode;
import com.shop.mall.dto.CartDTO;
import com.shop.mall.dto.OrderDTO;
import com.shop.mall.entity.*;
import com.shop.mall.exception.BusinessException;
import com.shop.mall.mapper.*;
import com.shop.mall.service.CouponService;
import com.shop.mall.service.OrderService;
import com.shop.mall.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final CartMapper cartMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final UserAddressMapper userAddressMapper;
    private final UserService userService;
    private final CouponService couponService;

    @Override
    @Transactional
    public Cart addToCart(CartDTO cartDTO) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        Product product = productMapper.selectById(cartDTO.getProductId());
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_FOUND);
        }
        
        if (!checkStock(cartDTO.getProductId(), cartDTO.getSkuId(), cartDTO.getQuantity())) {
            throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH);
        }
        
        Cart cart = cartMapper.selectOne(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, currentUser.getId())
                .eq(Cart::getProductId, cartDTO.getProductId())
                .eq(Cart::getSkuId, cartDTO.getSkuId() != null ? cartDTO.getSkuId() : 0)
        );
        
        if (cart != null) {
            cart.setQuantity(cart.getQuantity() + cartDTO.getQuantity());
            cartMapper.updateById(cart);
        } else {
            cart = new Cart();
            cart.setUserId(currentUser.getId());
            cart.setProductId(cartDTO.getProductId());
            cart.setSkuId(cartDTO.getSkuId());
            cart.setQuantity(cartDTO.getQuantity());
            cart.setSelected(1);
            cartMapper.insert(cart);
        }
        
        return cart;
    }

    @Override
    public Cart updateCartItem(Long cartId, Integer quantity) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        
        User currentUser = userService.getCurrentUser();
        if (!cart.getUserId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        if (!checkStock(cart.getProductId(), cart.getSkuId(), quantity)) {
            throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH);
        }
        
        cart.setQuantity(quantity);
        cartMapper.updateById(cart);
        return cart;
    }

    @Override
    public void removeFromCart(Long cartId) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart != null) {
            User currentUser = userService.getCurrentUser();
            if (cart.getUserId().equals(currentUser.getId())) {
                cartMapper.deleteById(cartId);
            }
        }
    }

    @Override
    public void clearCart() {
        User currentUser = userService.getCurrentUser();
        cartMapper.delete(
            new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, currentUser.getId())
        );
    }

    @Override
    public List<Cart> getCartList() {
        User currentUser = userService.getCurrentUser();
        List<Cart> carts = cartMapper.selectList(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, currentUser.getId())
                .orderByDesc(Cart::getCreateTime)
        );
        
        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            cart.setProduct(product);
            
            if (cart.getSkuId() != null && cart.getSkuId() > 0) {
                ProductSku sku = productSkuMapper.selectById(cart.getSkuId());
                cart.setSku(sku);
            }
        }
        
        return carts;
    }

    @Override
    public void selectCartItem(Long cartId, Boolean selected) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart != null) {
            User currentUser = userService.getCurrentUser();
            if (cart.getUserId().equals(currentUser.getId())) {
                cart.setSelected(selected ? 1 : 0);
                cartMapper.updateById(cart);
            }
        }
    }

    @Override
    public void selectAllCartItems(Boolean selected) {
        User currentUser = userService.getCurrentUser();
        cartMapper.selectList(
            new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, currentUser.getId())
        ).forEach(cart -> {
            cart.setSelected(selected ? 1 : 0);
            cartMapper.updateById(cart);
        });
    }

    @Override
    public BigDecimal getCartTotalAmount() {
        List<Cart> carts = getCartList();
        return carts.stream()
            .filter(c -> c.getSelected() == 1)
            .map(this::calculateCartItemPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateCartItemPrice(Cart cart) {
        BigDecimal price;
        if (cart.getSku() != null) {
            price = cart.getSku().getPrice();
        } else if (cart.getProduct() != null) {
            price = cart.getProduct().getPrice();
        } else {
            price = BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(cart.getQuantity()));
    }

    @Override
    @Transactional
    public Order createOrder(OrderDTO orderDTO) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        List<Cart> carts;
        if (orderDTO.getCartIds() != null && !orderDTO.getCartIds().isEmpty()) {
            carts = cartMapper.selectBatchIds(orderDTO.getCartIds());
            carts.removeIf(c -> !c.getUserId().equals(currentUser.getId()));
        } else {
            carts = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>()
                    .eq(Cart::getUserId, currentUser.getId())
                    .eq(Cart::getSelected, 1)
            );
        }
        
        if (carts.isEmpty()) {
            throw new BusinessException(ResultCode.CART_EMPTY);
        }
        
        for (Cart cart : carts) {
            if (!checkStock(cart.getProductId(), cart.getSkuId(), cart.getQuantity())) {
                throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH);
            }
        }
        
        UserAddress address = null;
        if (orderDTO.getAddressId() != null) {
            address = userAddressMapper.selectById(orderDTO.getAddressId());
        }
        
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(currentUser.getId());
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (Cart cart : carts) {
            Product product = productMapper.selectById(cart.getProductId());
            BigDecimal price;
            
            if (cart.getSkuId() != null && cart.getSkuId() > 0) {
                ProductSku sku = productSkuMapper.selectById(cart.getSkuId());
                price = sku.getPrice();
            } else {
                price = product.getPrice();
            }
            
            BigDecimal itemTotal = price.multiply(BigDecimal.valueOf(cart.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
            
            OrderItem item = new OrderItem();
            item.setProductId(cart.getProductId());
            item.setSkuId(cart.getSkuId());
            item.setProductName(product.getName());
            item.setProductImage(product.getMainImage());
            item.setPrice(price);
            item.setQuantity(cart.getQuantity());
            item.setTotalAmount(itemTotal);
            orderItems.add(item);
            
            decreaseStock(cart.getProductId(), cart.getSkuId(), cart.getQuantity());
        }
        
        order.setTotalAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (orderDTO.getCouponId() != null) {
            discountAmount = couponService.calculateDiscount(orderDTO.getCouponId(), totalAmount);
            order.setCouponId(orderDTO.getCouponId());
            couponService.useCoupon(orderDTO.getCouponId());
        }
        
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(totalAmount.add(order.getFreightAmount()).subtract(discountAmount));
        order.setStatus(0);
        
        if (address != null) {
            order.setReceiverName(address.getReceiverName());
            order.setReceiverPhone(address.getReceiverPhone());
            order.setReceiverProvince(address.getProvince());
            order.setReceiverCity(address.getCity());
            order.setReceiverDistrict(address.getDistrict());
            order.setReceiverAddress(address.getDetailAddress());
        } else {
            order.setReceiverName(orderDTO.getReceiverName());
            order.setReceiverPhone(orderDTO.getReceiverPhone());
            order.setReceiverProvince(orderDTO.getReceiverProvince());
            order.setReceiverCity(orderDTO.getReceiverCity());
            order.setReceiverDistrict(orderDTO.getReceiverDistrict());
            order.setReceiverAddress(orderDTO.getReceiverAddress());
        }
        
        order.setUserNote(orderDTO.getUserNote());
        orderMapper.insert(order);
        
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }
        
        cartMapper.deleteBatchIds(carts.stream().map(Cart::getId).toList());
        
        return order;
    }

    @Override
    public Order getOrderById(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        
        order.setOrderItems(orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id)
        ));
        
        return order;
    }

    @Override
    public Order getOrderByOrderNo(String orderNo) {
        Order order = orderMapper.selectOne(
            new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        
        order.setOrderItems(orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        ));
        
        return order;
    }

    @Override
    public Page<Order> getUserOrderPage(int page, int size, Integer status) {
        User currentUser = userService.getCurrentUser();
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Order::getUserId, currentUser.getId());
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        
        Page<Order> orderPage = orderMapper.selectPage(pageParam, wrapper);
        orderPage.getRecords().forEach(order -> {
            order.setOrderItems(orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
            ));
        });
        
        return orderPage;
    }

    @Override
    public Page<Order> getAllOrderPage(int page, int size, Integer status, String keyword) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Order::getOrderNo, keyword)
                .or().like(Order::getReceiverName, keyword)
                .or().like(Order::getReceiverPhone, keyword);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        
        Page<Order> orderPage = orderMapper.selectPage(pageParam, wrapper);
        orderPage.getRecords().forEach(order -> {
            order.setOrderItems(orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
            ));
        });
        
        return orderPage;
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = getOrderById(orderId);
        User currentUser = userService.getCurrentUser();
        
        if (!order.getUserId().equals(currentUser.getId()) && !"ADMIN".equals(currentUser.getRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        if (order.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        
        order.setStatus(4);
        orderMapper.updateById(order);
        
        for (OrderItem item : order.getOrderItems()) {
            decreaseStock(item.getProductId(), item.getSkuId(), -item.getQuantity());
        }
    }

    @Override
    @Transactional
    public void payOrder(Long orderId, Integer paymentType) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        
        order.setStatus(1);
        order.setPaymentType(paymentType);
        order.setPaymentTime(LocalDateTime.now());
        order.setPaymentNo(IdUtil.fastSimpleUUID());
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void shipOrder(Long orderId, String company, String trackingNo) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() != 1) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        
        order.setStatus(2);
        order.setDeliveryCompany(company);
        order.setDeliveryNo(trackingNo);
        order.setDeliveryTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void receiveOrder(Long orderId) {
        Order order = getOrderById(orderId);
        User currentUser = userService.getCurrentUser();
        
        if (!order.getUserId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        if (order.getStatus() != 2) {
            throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
        }
        
        order.setStatus(3);
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    @Override
    public Order updateOrderStatus(Long orderId, Integer status) {
        Order order = getOrderById(orderId);
        order.setStatus(status);
        orderMapper.updateById(order);
        return order;
    }

    @Override
    public void deleteOrder(Long orderId) {
        Order order = getOrderById(orderId);
        User currentUser = userService.getCurrentUser();
        
        if (!order.getUserId().equals(currentUser.getId()) && !"ADMIN".equals(currentUser.getRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        orderItemMapper.delete(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
        );
        orderMapper.deleteById(orderId);
    }

    @Override
    public BigDecimal calculateOrderAmount(List<Long> cartIds, Long couponId) {
        List<Cart> carts = cartMapper.selectBatchIds(cartIds);
        BigDecimal totalAmount = carts.stream()
            .map(this::calculateCartItemPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        if (couponId != null) {
            BigDecimal discount = couponService.calculateDiscount(couponId, totalAmount);
            totalAmount = totalAmount.subtract(discount);
        }
        
        return totalAmount;
    }

    @Override
    public boolean checkStock(Long productId, Long skuId, Integer quantity) {
        if (skuId != null && skuId > 0) {
            ProductSku sku = productSkuMapper.selectById(skuId);
            return sku != null && sku.getStock() >= quantity;
        } else {
            Product product = productMapper.selectById(productId);
            return product != null && product.getStock() >= quantity;
        }
    }

    @Override
    @Transactional
    public void decreaseStock(Long productId, Long skuId, Integer quantity) {
        if (skuId != null && skuId > 0) {
            ProductSku sku = productSkuMapper.selectById(skuId);
            sku.setStock(sku.getStock() - quantity);
            productSkuMapper.updateById(sku);
            
            Product product = productMapper.selectById(productId);
            product.setStock(product.getStock() - quantity);
            product.setSales(product.getSales() + quantity);
            productMapper.updateById(product);
        } else {
            Product product = productMapper.selectById(productId);
            product.setStock(product.getStock() - quantity);
            product.setSales(product.getSales() + quantity);
            productMapper.updateById(product);
        }
    }

    private String generateOrderNo() {
        return System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
    }
}
