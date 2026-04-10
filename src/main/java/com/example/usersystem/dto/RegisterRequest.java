package com.example.usersystem.dto;

import com.example.usersystem.validation.ValidPassword;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class RegisterRequest {

    @Size(min = 4, max = 20, message = "用户名长度必须在4-20个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名仅允许字母、数字、下划线")
    private String username;

    @Email(message = "邮箱格式不正确")
    private String email;

    @ValidPassword
    @Size(min = 8, max = 32, message = "密码长度必须在8-32个字符之间")
    private String password;
}
