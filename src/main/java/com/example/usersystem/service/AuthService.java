package com.example.usersystem.service;

import com.example.usersystem.dto.AuthResponse;
import com.example.usersystem.dto.LoginRequest;
import com.example.usersystem.dto.RegisterRequest;
import com.example.usersystem.entity.User;
import com.example.usersystem.repository.UserRepository;
import com.example.usersystem.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    private static final int MAX_FAILED_ATTEMPTS = 5;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        log.info("【模拟邮件发送】已向 {} 发送注册确认邮件，请查收！", user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameOrEmail(request.getLogin(), request.getLogin())
                .orElseThrow(() -> new BadCredentialsException("用户名或密码错误"));

        if (!user.isAccountNonLocked()) {
            throw new BadCredentialsException("账户已被锁定，请30分钟后再试");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getLogin(), request.getPassword())
            );

            user = (User) authentication.getPrincipal();
            resetFailedAttempts(user.getId());

            String token = jwtUtil.generateToken(user.getUsername(), request.isRememberMe());

            return new AuthResponse(token, user.getUsername(), user.getEmail());

        } catch (LockedException e) {
            throw new BadCredentialsException("账户已被锁定，请30分钟后再试");
        } catch (BadCredentialsException e) {
            String errorMessage = processFailedAttempt(user);
            throw new BadCredentialsException(errorMessage);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void resetFailedAttempts(Long userId) {
        userRepository.updateFailedAttempts(userId, 0);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String processFailedAttempt(User user) {
        int newFailedAttempts = user.getFailedAttempts() + 1;
        userRepository.updateFailedAttempts(user.getId(), newFailedAttempts);

        if (newFailedAttempts >= MAX_FAILED_ATTEMPTS) {
            userRepository.lockAccount(user.getId());
            log.warn("用户 {} 密码错误次数过多，账户已被锁定30分钟", user.getUsername());
            return "密码错误5次，账户已锁定30分钟";
        }

        return "用户名或密码错误，剩余尝试次数: " + (MAX_FAILED_ATTEMPTS - newFailedAttempts);
    }
}
