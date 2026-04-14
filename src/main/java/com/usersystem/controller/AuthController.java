package com.usersystem.controller;

import com.usersystem.dto.ApiResponse;
import com.usersystem.dto.AuthResponse;
import com.usersystem.dto.LoginRequest;
import com.usersystem.dto.PasswordResetConfirm;
import com.usersystem.dto.PasswordResetRequest;
import com.usersystem.dto.RegisterRequest;
import com.usersystem.service.AuthService;
import com.usersystem.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 认证控制器
 * 提供用户注册、登录、密码重置等认证相关的API接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthService authService;
    private final UserService userService;
    
    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }
    
    /**
     * 用户注册
     * 创建新用户账户并发送确认邮件
     *
     * @param request 注册请求，包含用户名、邮箱和密码
     * @return 包含JWT令牌和用户信息的响应
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("注册成功", response));
    }
    
    /**
     * 用户登录
     * 验证用户凭证并返回JWT令牌
     *
     * @param request 登录请求，包含用户名/邮箱、密码和记住我选项
     * @return 包含JWT令牌和用户信息的响应
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("登录成功", response));
    }
    
    /**
     * 请求密码重置
     * 根据用户邮箱发送密码重置链接
     *
     * @param request 密码重置请求，包含用户邮箱
     * @return 操作结果
     */
    @PostMapping("/password-reset/request")
    public ResponseEntity<ApiResponse<?>> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        userService.sendPasswordResetLink(request);
        return ResponseEntity.ok(ApiResponse.success("密码重置链接已发送到您的邮箱"));
    }
    
    /**
     * 确认密码重置
     * 验证重置令牌并设置新密码
     *
     * @param request 密码重置确认请求，包含令牌和新密码
     * @return 操作结果
     */
    @PostMapping("/password-reset/confirm")
    public ResponseEntity<ApiResponse<?>> confirmPasswordReset(@Valid @RequestBody PasswordResetConfirm request) {
        userService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("密码重置成功"));
    }
}
