package com.example.usersystem.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LoginRequest {

    @NotBlank(message = "用户名或邮箱不能为空")
    private String login;

    @NotBlank(message = "密码不能为空")
    private String password;

    private boolean rememberMe;
}
