package com.shop.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.common.PageResult;
import com.shop.mall.common.Result;
import com.shop.mall.dto.CartDTO;
import com.shop.mall.dto.OrderDTO;
import com.shop.mall.entity.Cart;
import com.shop.mall.entity.Order;
import com.shop.mall.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Cart", description = "Cart APIs")
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final OrderService orderService;

    @Operation(summary = "Get cart list")
    @GetMapping
    public Result<List<Cart>> getCartList() {
        return Result.success(orderService.getCartList());
    }

    @Operation(summary = "Add to cart")
    @PostMapping
    public Result<Cart> addToCart(@RequestBody CartDTO cartDTO) {
        return Result.success(orderService.addToCart(cartDTO));
    }

    @Operation(summary = "Update cart item quantity")
    @PutMapping("/{id}")
    public Result<Cart> updateCartItem(@PathVariable Long id, @RequestParam Integer quantity) {
        return Result.success(orderService.updateCartItem(id, quantity));
    }

    @Operation(summary = "Remove from cart")
    @DeleteMapping("/{id}")
    public Result<Void> removeFromCart(@PathVariable Long id) {
        orderService.removeFromCart(id);
        return Result.success();
    }

    @Operation(summary = "Clear cart")
    @DeleteMapping
    public Result<Void> clearCart() {
        orderService.clearCart();
        return Result.success();
    }

    @Operation(summary = "Select cart item")
    @PutMapping("/{id}/select")
    public Result<Void> selectCartItem(@PathVariable Long id, @RequestParam Boolean selected) {
        orderService.selectCartItem(id, selected);
        return Result.success();
    }

    @Operation(summary = "Select all cart items")
    @PutMapping("/select-all")
    public Result<Void> selectAllCartItems(@RequestParam Boolean selected) {
        orderService.selectAllCartItems(selected);
        return Result.success();
    }

    @Operation(summary = "Get cart total amount")
    @GetMapping("/total")
    public Result<BigDecimal> getCartTotalAmount() {
        return Result.success(orderService.getCartTotalAmount());
    }
}

@Tag(name = "Order", description = "Order APIs")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Create order")
    @PostMapping
    public Result<Order> createOrder(@RequestBody OrderDTO orderDTO) {
        return Result.success(orderService.createOrder(orderDTO));
    }

    @Operation(summary = "Get user orders")
    @GetMapping
    public Result<PageResult<Order>> getUserOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        Page<Order> orderPage = orderService.getUserOrderPage(page, size, status);
        PageResult<Order> result = PageResult.of(
            orderPage.getRecords(), orderPage.getTotal(), orderPage.getSize(), orderPage.getCurrent()
        );
        return Result.success(result);
    }

    @Operation(summary = "Get order by ID")
    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Long id) {
        return Result.success(orderService.getOrderById(id));
    }

    @Operation(summary = "Get order by order number")
    @GetMapping("/no/{orderNo}")
    public Result<Order> getOrderByOrderNo(@PathVariable String orderNo) {
        return Result.success(orderService.getOrderByOrderNo(orderNo));
    }

    @Operation(summary = "Cancel order")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.success();
    }

    @Operation(summary = "Pay order")
    @PutMapping("/{id}/pay")
    public Result<Void> payOrder(@PathVariable Long id, @RequestParam Integer paymentType) {
        orderService.payOrder(id, paymentType);
        return Result.success();
    }

    @Operation(summary = "Confirm receive order")
    @PutMapping("/{id}/receive")
    public Result<Void> receiveOrder(@PathVariable Long id) {
        orderService.receiveOrder(id);
        return Result.success();
    }

    @Operation(summary = "Calculate order amount")
    @PostMapping("/calculate")
    public Result<BigDecimal> calculateOrderAmount(
            @RequestBody List<Long> cartIds,
            @RequestParam(required = false) Long couponId) {
        return Result.success(orderService.calculateOrderAmount(cartIds, couponId));
    }
}

@Tag(name = "Admin - Order", description = "Admin Order Management APIs")
@RestController
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
class AdminOrderController {

    private final OrderService orderService;

    @Operation(summary = "Get all orders")
    @GetMapping
    public Result<Page<Order>> getAllOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(orderService.getAllOrderPage(page, size, status, keyword));
    }

    @Operation(summary = "Ship order")
    @PutMapping("/{id}/ship")
    public Result<Void> shipOrder(
            @PathVariable Long id,
            @RequestParam String company,
            @RequestParam String trackingNo) {
        orderService.shipOrder(id, company, trackingNo);
        return Result.success();
    }

    @Operation(summary = "Update order status")
    @PutMapping("/{id}/status")
    public Result<Void> updateOrderStatus(@PathVariable Long id, @RequestParam Integer status) {
        orderService.updateOrderStatus(id, status);
        return Result.success();
    }

    @Operation(summary = "Delete order")
    @DeleteMapping("/{id}")
    public Result<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return Result.success();
    }
}
