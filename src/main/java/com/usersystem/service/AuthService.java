package com.usersystem.service;

import com.usersystem.constant.Constants;
import com.usersystem.dto.AuthResponse;
import com.usersystem.dto.LoginRequest;
import com.usersystem.dto.RegisterRequest;
import com.usersystem.entity.User;
import com.usersystem.exception.BusinessException;
import com.usersystem.repository.UserRepository;
import com.usersystem.security.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证服务类
 * 提供用户注册、登录等认证相关功能
 */
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    
    public AuthService(UserRepository userRepository, 
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.authenticationManager = authenticationManager;
    }
    
    /**
     * 用户注册
     * 验证用户名和邮箱唯一性，加密密码后保存用户
     *
     * @param request 注册请求
     * @return 认证响应，包含JWT Token
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已被使用");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmailVerified(false);
        user.setFailedLoginAttempts(0);

        User savedUser = userRepository.save(user);

        sendConfirmationEmail(savedUser);

        String token = tokenProvider.generateToken(savedUser.getUsername(), false);
        Long expiresIn = tokenProvider.getExpiration(false);

        logger.info("用户注册成功: username={}, email={}", savedUser.getUsername(), savedUser.getEmail());

        return new AuthResponse(token, expiresIn, savedUser.getUsername(), savedUser.getEmail());
    }

    /**
     * 用户登录
     * 验证用户凭据，处理账户锁定逻辑，生成JWT Token
     *
     * @param request 登录请求
     * @return 认证响应，包含JWT Token
     */
    @Transactional(noRollbackFor = BusinessException.class)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameOrEmail(request.getUsernameOrEmail(), request.getUsernameOrEmail())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        
        if (user.getLockedUntil() != null) {
            if (user.getLockedUntil().isAfter(LocalDateTime.now())) {
                long remainingMinutes = java.time.Duration.between(
                        LocalDateTime.now(), user.getLockedUntil()).toMinutes();
                throw new BusinessException("账户已被锁定，请在 " + remainingMinutes + " 分钟后重试");
            } else {
                user.setFailedLoginAttempts(0);
                user.setLockedUntil(null);
                userRepository.save(user);
            }
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            handleFailedLogin(user);
        }
        
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), request.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);
        
        String token = tokenProvider.generateToken(user.getUsername(), request.isRememberMe());
        Long expiresIn = tokenProvider.getExpiration(request.isRememberMe());
        
        logger.info("用户登录成功: username={}", user.getUsername());
        
        return new AuthResponse(token, expiresIn, user.getUsername(), user.getEmail());
    }
    
    /**
     * 处理登录失败
     * 增加失败次数，如果达到最大次数则锁定账户
     *
     * @param user 用户实体
     */
    private void handleFailedLogin(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= Constants.MAX_LOGIN_ATTEMPTS) {
            user.setLockedUntil(LocalDateTime.now().plusMinutes(Constants.LOCK_DURATION_MINUTES));
            logger.warn("账户已被锁定: username={}, attempts={}", user.getUsername(), attempts);
        }

        userRepository.save(user);

        if (attempts >= Constants.MAX_LOGIN_ATTEMPTS) {
            throw new BusinessException("密码错误次数过多，账户已被锁定30分钟");
        } else {
            int remainingAttempts = Constants.MAX_LOGIN_ATTEMPTS - attempts;
            throw new BusinessException("密码错误，还剩 " + remainingAttempts + " 次尝试机会");
        }
    }
    
    /**
     * 发送确认邮件（模拟）
     *
     * @param user 用户实体
     */
    private void sendConfirmationEmail(User user) {
        logger.info("=== 模拟发送确认邮件 ===");
        logger.info("收件人: {}", user.getEmail());
        logger.info("用户名: {}", user.getUsername());
        logger.info("邮件内容: 欢迎注册用户系统，请点击链接完成邮箱验证");
        logger.info("=== 邮件发送完成 ===");
    }
}
