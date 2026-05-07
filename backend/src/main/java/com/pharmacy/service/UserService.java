package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.common.PageResult;
import com.pharmacy.dto.LoginRequest;
import com.pharmacy.dto.PasswordRequest;
import com.pharmacy.dto.RegisterRequest;
import com.pharmacy.entity.User;

import java.util.Map;

/**
 * User Service Interface
 */
public interface UserService extends IService<User> {
    
    /**
     * User login
     */
    Map<String, Object> login(LoginRequest request);
    
    /**
     * User registration
     */
    void register(RegisterRequest request);
    
    /**
     * Get user profile
     */
    User getProfile(Long userId);
    
    /**
     * Update user profile
     */
    void updateProfile(Long userId, User user);
    
    /**
     * Change password
     */
    void changePassword(Long userId, PasswordRequest request);
    
    /**
     * Get user list (admin)
     */
    PageResult<User> getUserList(int page, int size, String username, Integer status);
    
    /**
     * Update user status (admin)
     */
    void updateUserStatus(Long userId, Integer status);
}
