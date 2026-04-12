package com.example.usersystem.service.impl;

import com.example.usersystem.dto.*;
import com.example.usersystem.entity.User;
import com.example.usersystem.exception.AccountLockedException;
import com.example.usersystem.exception.AppException;
import com.example.usersystem.exception.BadRequestException;
import com.example.usersystem.exception.ResourceNotFoundException;
import com.example.usersystem.repository.UserRepository;
import com.example.usersystem.security.JwtTokenProvider;
import com.example.usersystem.security.UserPrincipal;
import com.example.usersystem.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    private final Map<String, String> resetCodeCache = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> resetCodeExpiry = new ConcurrentHashMap<>();

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_TIME_DURATION_MINUTES = 30;

    @Override
    @Transactional
    public JwtAuthenticationResponse authenticateUser(LoginRequest loginRequest) {
        User user = userRepository.findByUsernameOrEmail(
                        loginRequest.getUsernameOrEmail(), 
                        loginRequest.getUsernameOrEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid username/email or password"));

        if (!user.isAccountNonLocked()) {
            throw new AccountLockedException("Account is locked due to too many failed attempts. " +
                    "Please try again after " + LOCK_TIME_DURATION_MINUTES + " minutes.");
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            if (user.getFailedAttempts() > 0) {
                resetFailedAttempts(user.getId());
            }

            String jwt = tokenProvider.generateToken(authentication, loginRequest.isRememberMe());
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

            log.info("User logged in successfully: {}", userPrincipal.getUsername());

            return new JwtAuthenticationResponse(
                    jwt,
                    userPrincipal.getId(),
                    userPrincipal.getUsername(),
                    userPrincipal.getEmail()
            );

        } catch (BadCredentialsException e) {
            handleFailedLogin(user);
            throw new BadCredentialsException("Invalid username/email or password");
        }
    }

    @Override
    @Transactional
    public ApiResponse registerUser(SignUpRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            throw new BadRequestException("Username is already taken!");
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new BadRequestException("Email is already in use!");
        }

        User user = User.builder()
                .username(signUpRequest.getUsername())
                .email(signUpRequest.getEmail())
                .password(passwordEncoder.encode(signUpRequest.getPassword()))
                .enabled(true)
                .failedAttempts(0)
                .build();

        userRepository.save(user);

        log.info("Confirmation email sent to: {}", user.getEmail());
        log.info("User registered successfully: {}", user.getUsername());

        return ApiResponse.success("User registered successfully! Please check your email for confirmation.");
    }

    @Override
    @Transactional
    public ApiResponse resetPassword(PasswordResetRequest passwordResetRequest) {
        User user = userRepository.findByEmail(passwordResetRequest.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", passwordResetRequest.getEmail()));

        String cachedCode = resetCodeCache.get(passwordResetRequest.getEmail());
        LocalDateTime expiry = resetCodeExpiry.get(passwordResetRequest.getEmail());

        if (cachedCode == null || expiry == null || expiry.isBefore(LocalDateTime.now())) {
            resetCodeCache.remove(passwordResetRequest.getEmail());
            resetCodeExpiry.remove(passwordResetRequest.getEmail());
            throw new BadRequestException("Verification code is invalid or has expired");
        }

        if (!cachedCode.equals(passwordResetRequest.getVerificationCode())) {
            throw new BadRequestException("Invalid verification code");
        }

        user.setPassword(passwordEncoder.encode(passwordResetRequest.getNewPassword()));
        userRepository.save(user);

        resetCodeCache.remove(passwordResetRequest.getEmail());
        resetCodeExpiry.remove(passwordResetRequest.getEmail());

        log.info("Password reset successfully for user: {}", user.getEmail());

        return ApiResponse.success("Password reset successfully!");
    }

    @Override
    public ApiResponse sendResetCode(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        String code = generateVerificationCode();
        resetCodeCache.put(email, code);
        resetCodeExpiry.put(email, LocalDateTime.now().plusMinutes(10));

        log.info("Password reset verification code sent to: {}", email);
        log.info("Verification code (for testing): {}", code);

        return ApiResponse.success("Verification code sent to your email");
    }

    private void handleFailedLogin(User user) {
        int failedAttempts = user.getFailedAttempts() + 1;
        user.setFailedAttempts(failedAttempts);

        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            user.setLockTime(LocalDateTime.now());
            log.warn("Account locked for user: {} due to {} failed login attempts", user.getUsername(), failedAttempts);
        }

        userRepository.save(user);
    }

    private void resetFailedAttempts(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found"));
        user.setFailedAttempts(0);
        user.setLockTime(null);
        userRepository.save(user);
    }

    private String generateVerificationCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}
