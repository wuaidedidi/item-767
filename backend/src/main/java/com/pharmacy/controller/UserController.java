package com.pharmacy.controller;

import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.dto.PasswordRequest;
import com.pharmacy.entity.User;
import com.pharmacy.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * User Controller
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Get current user profile
     */
    @GetMapping("/profile")
    public Result<User> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getProfile(userId);
        return Result.success(user);
    }

    /**
     * Update current user profile
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(HttpServletRequest request, @RequestBody User user) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updateProfile(userId, user);
        return Result.success("个人信息更新成功", null);
    }

    /**
     * Change password
     */
    @PutMapping("/password")
    public Result<Void> changePassword(HttpServletRequest request, 
                                        @Valid @RequestBody PasswordRequest passwordRequest) {
        Long userId = (Long) request.getAttribute("userId");
        userService.changePassword(userId, passwordRequest);
        return Result.success("密码修改成功", null);
    }

    /**
     * Get user list (admin only)
     */
    @GetMapping("/list")
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {
        PageResult<User> result = userService.getUserList(page, size, username, status);
        return Result.success(result);
    }

    /**
     * Get user by ID (admin only)
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getProfile(id);
        return Result.success(user);
    }

    /**
     * Update user (admin only)
     */
    @PutMapping("/{id}")
    public Result<Void> updateUser(HttpServletRequest request, @PathVariable Long id, @RequestBody User user) {
        Long currentUserId = (Long) request.getAttribute("userId");
        // 阻止用户修改自己的角色
        if (id.equals(currentUserId) && user.getRole() != null) {
            User currentUser = userService.getProfile(currentUserId);
            if (currentUser.getRole() != null && !currentUser.getRole().equals(user.getRole())) {
                return Result.fail("不能修改自己的角色");
            }
        }
        user.setId(id);
        userService.updateById(user);
        return Result.success("用户更新成功", null);
    }

    /**
     * Update user status (admin only)
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return Result.success("状态更新成功", null);
    }
}
