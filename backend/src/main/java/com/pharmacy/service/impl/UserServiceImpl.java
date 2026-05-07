package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.common.PageResult;
import com.pharmacy.dto.LoginRequest;
import com.pharmacy.dto.PasswordRequest;
import com.pharmacy.dto.RegisterRequest;
import com.pharmacy.entity.User;
import com.pharmacy.exception.BusinessException;
import com.pharmacy.mapper.UserMapper;
import com.pharmacy.security.JwtUtil;
import com.pharmacy.security.PasswordEncoder;
import com.pharmacy.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * User Service Implementation
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Map<String, Object> login(LoginRequest request) {
        logger.info("User login attempt: {}", request.getUsername());
        
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (!PasswordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (user.getStatus() != 1) {
            throw new BusinessException("账户已被禁用");
        }
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));
        
        logger.info("User logged in successfully: {}", user.getUsername());
        return result;
    }

    @Override
    public void register(RegisterRequest request) {
        logger.info("User registration attempt: {}", request.getUsername());
        
        // Check if username exists
        long count = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(PasswordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole(0); // Default to employee
        user.setStatus(1); // Default to enabled
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        this.save(user);
        logger.info("User registered successfully: {}", user.getUsername());
    }

    @Override
    public User getProfile(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return sanitizeUser(user);
    }

    @Override
    public void updateProfile(Long userId, User updateUser) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (StringUtils.hasText(updateUser.getRealName())) {
            user.setRealName(updateUser.getRealName());
        }
        if (StringUtils.hasText(updateUser.getPhone())) {
            user.setPhone(updateUser.getPhone());
        }
        if (StringUtils.hasText(updateUser.getEmail())) {
            user.setEmail(updateUser.getEmail());
        }
        user.setUpdateTime(LocalDateTime.now());
        
        this.updateById(user);
        logger.info("User profile updated: {}", user.getUsername());
    }

    @Override
    public void changePassword(Long userId, PasswordRequest request) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        if (!PasswordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        user.setPassword(PasswordEncoder.encode(request.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        this.updateById(user);
        
        logger.info("User password changed: {}", user.getUsername());
    }

    @Override
    public PageResult<User> getUserList(int page, int size, String username, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreateTime);
        
        Page<User> pageResult = this.page(new Page<>(page, size), wrapper);
        
        // Sanitize passwords
        pageResult.getRecords().forEach(u -> u.setPassword(null));
        
        return new PageResult<>(pageResult.getRecords(), pageResult.getTotal(), 
                pageResult.getCurrent(), pageResult.getSize());
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        this.updateById(user);
        
        logger.info("User status updated: {} -> {}", user.getUsername(), status);
    }

    private User sanitizeUser(User user) {
        user.setPassword(null);
        return user;
    }
}
