package com.shop.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.common.Result;
import com.shop.mall.entity.Coupon;
import com.shop.mall.entity.UserCoupon;
import com.shop.mall.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Coupon", description = "Coupon APIs")
@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @Operation(summary = "Get available coupons")
    @GetMapping("/available")
    public Result<List<Coupon>> getAvailableCoupons() {
        return Result.success(couponService.getAvailableCoupons());
    }

    @Operation(summary = "Get coupon by ID")
    @GetMapping("/{id}")
    public Result<Coupon> getCouponById(@PathVariable Long id) {
        return Result.success(couponService.getCouponById(id));
    }

    @Operation(summary = "Claim coupon")
    @PostMapping("/{id}/claim")
    public Result<UserCoupon> claimCoupon(@PathVariable Long id) {
        return Result.success(couponService.claimCoupon(id));
    }

    @Operation(summary = "Get user coupons")
    @GetMapping("/my")
    public Result<List<UserCoupon>> getUserCoupons(@RequestParam(required = false) Integer status) {
        return Result.success(couponService.getUserCoupons(status));
    }

    @Operation(summary = "Calculate discount")
    @PostMapping("/{id}/calculate")
    public Result<BigDecimal> calculateDiscount(
            @PathVariable Long id,
            @RequestParam BigDecimal orderAmount) {
        return Result.success(couponService.calculateDiscount(id, orderAmount));
    }
}

@Tag(name = "Admin - Coupon", description = "Admin Coupon Management APIs")
@RestController
@RequestMapping("/admin/coupons")
@RequiredArgsConstructor
class AdminCouponController {

    private final CouponService couponService;

    @Operation(summary = "Get coupon list")
    @GetMapping
    public Result<Page<Coupon>> getCouponPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.success(couponService.getCouponPage(page, size, status));
    }

    @Operation(summary = "Create coupon")
    @PostMapping
    public Result<Coupon> createCoupon(@RequestBody Coupon coupon) {
        return Result.success(couponService.createCoupon(coupon));
    }

    @Operation(summary = "Update coupon")
    @PutMapping("/{id}")
    public Result<Coupon> updateCoupon(@PathVariable Long id, @RequestBody Coupon coupon) {
        coupon.setId(id);
        return Result.success(couponService.updateCoupon(coupon));
    }

    @Operation(summary = "Delete coupon")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return Result.success();
    }
}
