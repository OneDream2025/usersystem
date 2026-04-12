package com.example.usersystem.service;

import com.example.usersystem.dto.*;

public interface AuthService {

    JwtAuthenticationResponse authenticateUser(LoginRequest loginRequest);

    ApiResponse registerUser(SignUpRequest signUpRequest);

    ApiResponse resetPassword(PasswordResetRequest passwordResetRequest);

    ApiResponse sendResetCode(String email);
}
