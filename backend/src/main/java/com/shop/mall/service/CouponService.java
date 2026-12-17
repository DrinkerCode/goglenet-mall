package com.shop.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.entity.Coupon;
import com.shop.mall.entity.UserCoupon;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {
    Coupon getCouponById(Long id);
    Coupon getCouponByCode(String code);
    Page<Coupon> getCouponPage(int page, int size, Integer status);
    List<Coupon> getAvailableCoupons();
    Coupon createCoupon(Coupon coupon);
    Coupon updateCoupon(Coupon coupon);
    void deleteCoupon(Long id);
    
    UserCoupon claimCoupon(Long couponId);
    List<UserCoupon> getUserCoupons(Integer status);
    BigDecimal calculateDiscount(Long couponId, BigDecimal orderAmount);
    void useCoupon(Long userCouponId);
    boolean validateCoupon(Long couponId, BigDecimal orderAmount);
}
