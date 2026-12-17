package com.shop.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.mall.common.ResultCode;
import com.shop.mall.config.JwtTokenUtil;
import com.shop.mall.dto.LoginRequest;
import com.shop.mall.dto.RegisterRequest;
import com.shop.mall.entity.User;
import com.shop.mall.entity.UserAddress;
import com.shop.mall.exception.BusinessException;
import com.shop.mall.mapper.UserAddressMapper;
import com.shop.mall.mapper.UserMapper;
import com.shop.mall.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserAddressMapper userAddressMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    @Override
    public String login(LoginRequest request) {
        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())
                .or()
                .eq(User::getEmail, request.getUsername())
        );
        
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        
        if (user.getStatus() != 1) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }
        
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        return jwtTokenUtil.generateToken(user.getUsername(), user.getRole());
    }

    @Override
    @Transactional
    public User register(RegisterRequest request) {
        Long count = userMapper.selectCount(
            new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())
                .or()
                .eq(StringUtils.hasText(request.getEmail()), User::getEmail, request.getEmail())
        );
        
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_EXISTS);
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setRole("USER");
        user.setStatus(1);
        
        userMapper.insert(user);
        return user;
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, userDetails.getUsername())
        );
    }

    @Override
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }

    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectOne(
            new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
    }

    @Override
    public Page<User> getUserPage(int page, int size, String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getUsername, keyword)
                .or().like(User::getEmail, keyword)
                .or().like(User::getNickname, keyword);
        }
        
        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public User updateUser(User user) {
        User existingUser = getUserById(user.getId());
        
        if (StringUtils.hasText(user.getEmail()) && !user.getEmail().equals(existingUser.getEmail())) {
            Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                    .eq(User::getEmail, user.getEmail())
                    .ne(User::getId, user.getId())
            );
            if (count > 0) {
                throw new BusinessException(ResultCode.USER_EXISTS);
            }
        }
        
        user.setPassword(null);
        userMapper.updateById(user);
        return getUserById(user.getId());
    }

    @Override
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUserById(userId);
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        User user = getUserById(id);
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public List<UserAddress> getUserAddresses(Long userId) {
        return userAddressMapper.selectList(
            new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime)
        );
    }

    @Override
    public UserAddress getAddressById(Long id) {
        UserAddress address = userAddressMapper.selectById(id);
        if (address == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        return address;
    }

    @Override
    @Transactional
    public UserAddress addAddress(UserAddress address) {
        User currentUser = getCurrentUser();
        address.setUserId(currentUser.getId());
        
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }
        
        if (address.getIsDefault() == 1) {
            setDefaultAddress(currentUser.getId(), null);
        }
        
        userAddressMapper.insert(address);
        return address;
    }

    @Override
    @Transactional
    public UserAddress updateAddress(UserAddress address) {
        UserAddress existingAddress = getAddressById(address.getId());
        User currentUser = getCurrentUser();
        
        if (!existingAddress.getUserId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            setDefaultAddress(currentUser.getId(), null);
        }
        
        userAddressMapper.updateById(address);
        return getAddressById(address.getId());
    }

    @Override
    public void deleteAddress(Long id) {
        UserAddress address = getAddressById(id);
        User currentUser = getCurrentUser();
        
        if (!address.getUserId().equals(currentUser.getId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        userAddressMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void setDefaultAddress(Long userId, Long addressId) {
        userAddressMapper.selectList(
            new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, 1)
        ).forEach(addr -> {
            addr.setIsDefault(0);
            userAddressMapper.updateById(addr);
        });
        
        if (addressId != null) {
            UserAddress address = userAddressMapper.selectById(addressId);
            if (address != null && address.getUserId().equals(userId)) {
                address.setIsDefault(1);
                userAddressMapper.updateById(address);
            }
        }
    }
}
