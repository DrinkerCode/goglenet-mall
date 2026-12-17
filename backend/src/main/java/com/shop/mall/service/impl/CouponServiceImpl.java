package com.shop.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.common.ResultCode;
import com.shop.mall.entity.Coupon;
import com.shop.mall.entity.User;
import com.shop.mall.entity.UserCoupon;
import com.shop.mall.exception.BusinessException;
import com.shop.mall.mapper.CouponMapper;
import com.shop.mall.mapper.UserCouponMapper;
import com.shop.mall.service.CouponService;
import com.shop.mall.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;
    private final UserService userService;

    @Override
    public Coupon getCouponById(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new BusinessException(ResultCode.COUPON_NOT_FOUND);
        }
        return coupon;
    }

    @Override
    public Coupon getCouponByCode(String code) {
        return couponMapper.selectOne(
            new LambdaQueryWrapper<Coupon>().eq(Coupon::getCode, code)
        );
    }

    @Override
    public Page<Coupon> getCouponPage(int page, int size, Integer status) {
        Page<Coupon> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        
        wrapper.orderByDesc(Coupon::getCreateTime);
        return couponMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<Coupon> getAvailableCoupons() {
        LocalDateTime now = LocalDateTime.now();
        return couponMapper.selectList(
            new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getStatus, 1)
                .le(Coupon::getStartTime, now)
                .ge(Coupon::getEndTime, now)
                .apply("total > used")
        );
    }

    @Override
    public Coupon createCoupon(Coupon coupon) {
        coupon.setUsed(0);
        coupon.setStatus(1);
        couponMapper.insert(coupon);
        return coupon;
    }

    @Override
    public Coupon updateCoupon(Coupon coupon) {
        couponMapper.updateById(coupon);
        return coupon;
    }

    @Override
    public void deleteCoupon(Long id) {
        couponMapper.deleteById(id);
    }

    @Override
    @Transactional
    public UserCoupon claimCoupon(Long couponId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        Coupon coupon = getCouponById(couponId);
        
        if (coupon.getStatus() != 1) {
            throw new BusinessException(ResultCode.COUPON_NOT_FOUND);
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            throw new BusinessException(ResultCode.COUPON_EXPIRED);
        }
        
        if (coupon.getTotal() <= coupon.getUsed()) {
            throw new BusinessException(ResultCode.COUPON_NOT_FOUND);
        }
        
        Long userCouponCount = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, currentUser.getId())
                .eq(UserCoupon::getCouponId, couponId)
        );
        
        if (userCouponCount >= coupon.getPerLimit()) {
            throw new BusinessException(ResultCode.COUPON_USED);
        }
        
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(currentUser.getId());
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0);
        userCouponMapper.insert(userCoupon);
        
        coupon.setUsed(coupon.getUsed() + 1);
        couponMapper.updateById(coupon);
        
        return userCoupon;
    }

    @Override
    public List<UserCoupon> getUserCoupons(Integer status) {
        User currentUser = userService.getCurrentUser();
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(UserCoupon::getUserId, currentUser.getId());
        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        wrapper.orderByDesc(UserCoupon::getCreateTime);
        
        List<UserCoupon> userCoupons = userCouponMapper.selectList(wrapper);
        userCoupons.forEach(uc -> {
            uc.setCoupon(couponMapper.selectById(uc.getCouponId()));
        });
        
        return userCoupons;
    }

    @Override
    public BigDecimal calculateDiscount(Long couponId, BigDecimal orderAmount) {
        Coupon coupon = getCouponById(couponId);
        
        if (!validateCoupon(couponId, orderAmount)) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal discount;
        switch (coupon.getType()) {
            case 1:
                discount = coupon.getValue();
                break;
            case 2:
                discount = orderAmount.multiply(coupon.getValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                if (coupon.getMaxDiscount() != null && discount.compareTo(coupon.getMaxDiscount()) > 0) {
                    discount = coupon.getMaxDiscount();
                }
                break;
            case 3:
                discount = coupon.getValue();
                break;
            default:
                discount = BigDecimal.ZERO;
        }
        
        return discount;
    }

    @Override
    @Transactional
    public void useCoupon(Long userCouponId) {
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon == null) {
            throw new BusinessException(ResultCode.COUPON_NOT_FOUND);
        }
        
        userCoupon.setStatus(1);
        userCoupon.setUseTime(LocalDateTime.now());
        userCouponMapper.updateById(userCoupon);
    }

    @Override
    public boolean validateCoupon(Long couponId, BigDecimal orderAmount) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            return false;
        }
        
        if (orderAmount.compareTo(coupon.getMinAmount()) < 0) {
            return false;
        }
        
        return true;
    }
}
