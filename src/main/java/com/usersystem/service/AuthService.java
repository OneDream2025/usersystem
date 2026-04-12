package com.usersystem.service;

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
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;

import java.time.LocalDateTime;

@Service
public class AuthService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 30;
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final TransactionTemplate transactionTemplate;
    
    public AuthService(UserRepository userRepository, 
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider,
                       AuthenticationManager authenticationManager,
                       TransactionTemplate transactionTemplate) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.authenticationManager = authenticationManager;
        this.transactionTemplate = transactionTemplate;
    }
    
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
    
    @Transactional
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
        
        try {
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
            
        } catch (Exception e) {
            throw handleFailedLogin(user);
        }
    }
    
    private BusinessException handleFailedLogin(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);
        
        if (attempts >= MAX_LOGIN_ATTEMPTS) {
            user.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES));
            logger.warn("账户已被锁定: username={}, attempts={}", user.getUsername(), attempts);
        }
        
        transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        transactionTemplate.executeWithoutResult(status -> {
            userRepository.save(user);
        });
        
        if (attempts >= MAX_LOGIN_ATTEMPTS) {
            return new BusinessException("密码错误次数过多，账户已被锁定30分钟");
        } else {
            int remainingAttempts = MAX_LOGIN_ATTEMPTS - attempts;
            return new BusinessException("密码错误，还剩 " + remainingAttempts + " 次尝试机会");
        }
    }
    
    private void sendConfirmationEmail(User user) {
        logger.info("=== 模拟发送确认邮件 ===");
        logger.info("收件人: {}", user.getEmail());
        logger.info("用户名: {}", user.getUsername());
        logger.info("邮件内容: 欢迎注册用户系统，请点击链接完成邮箱验证");
        logger.info("=== 邮件发送完成 ===");
    }
}
