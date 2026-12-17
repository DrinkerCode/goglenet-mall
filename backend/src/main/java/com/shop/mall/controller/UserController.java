package com.shop.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.common.Result;
import com.shop.mall.entity.User;
import com.shop.mall.entity.UserAddress;
import com.shop.mall.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "User", description = "User APIs")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get user addresses")
    @GetMapping("/addresses")
    public Result<List<UserAddress>> getAddresses() {
        User currentUser = userService.getCurrentUser();
        return Result.success(userService.getUserAddresses(currentUser.getId()));
    }

    @Operation(summary = "Add user address")
    @PostMapping("/addresses")
    public Result<UserAddress> addAddress(@RequestBody UserAddress address) {
        return Result.success(userService.addAddress(address));
    }

    @Operation(summary = "Update user address")
    @PutMapping("/addresses/{id}")
    public Result<UserAddress> updateAddress(@PathVariable Long id, @RequestBody UserAddress address) {
        address.setId(id);
        return Result.success(userService.updateAddress(address));
    }

    @Operation(summary = "Delete user address")
    @DeleteMapping("/addresses/{id}")
    public Result<Void> deleteAddress(@PathVariable Long id) {
        userService.deleteAddress(id);
        return Result.success();
    }

    @Operation(summary = "Set default address")
    @PutMapping("/addresses/{id}/default")
    public Result<Void> setDefaultAddress(@PathVariable Long id) {
        User currentUser = userService.getCurrentUser();
        userService.setDefaultAddress(currentUser.getId(), id);
        return Result.success();
    }

    @Operation(summary = "Update user profile")
    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestBody User user) {
        User currentUser = userService.getCurrentUser();
        user.setId(currentUser.getId());
        return Result.success(userService.updateUser(user));
    }

    @Operation(summary = "Update password")
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestParam String oldPassword, @RequestParam String newPassword) {
        User currentUser = userService.getCurrentUser();
        userService.updatePassword(currentUser.getId(), oldPassword, newPassword);
        return Result.success();
    }
}

@Tag(name = "Admin - User", description = "Admin User Management APIs")
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
class AdminUserController {

    private final UserService userService;

    @Operation(summary = "Get user list")
    @GetMapping
    public Result<Page<User>> getUserPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(userService.getUserPage(page, size, keyword));
    }

    @Operation(summary = "Get user by ID")
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @Operation(summary = "Update user")
    @PutMapping("/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        return Result.success(userService.updateUser(user));
    }

    @Operation(summary = "Delete user")
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @Operation(summary = "Update user status")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }
}
