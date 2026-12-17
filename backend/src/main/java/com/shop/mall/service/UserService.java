package com.shop.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.dto.LoginRequest;
import com.shop.mall.dto.RegisterRequest;
import com.shop.mall.dto.UserDTO;
import com.shop.mall.entity.User;
import com.shop.mall.entity.UserAddress;

import java.util.List;

public interface UserService {
    String login(LoginRequest request);
    User register(RegisterRequest request);
    User getCurrentUser();
    User getUserById(Long id);
    User getUserByUsername(String username);
    Page<User> getUserPage(int page, int size, String keyword);
    User updateUser(User user);
    void deleteUser(Long id);
    void updatePassword(Long userId, String oldPassword, String newPassword);
    void updateStatus(Long id, Integer status);
    
    List<UserAddress> getUserAddresses(Long userId);
    UserAddress getAddressById(Long id);
    UserAddress addAddress(UserAddress address);
    UserAddress updateAddress(UserAddress address);
    void deleteAddress(Long id);
    void setDefaultAddress(Long userId, Long addressId);
}
