package com.usersystem.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import static com.usersystem.constant.Constants.PASSWORD_MAX_LENGTH;
import static com.usersystem.constant.Constants.PASSWORD_MIN_LENGTH;
import static com.usersystem.constant.Constants.PASSWORD_PATTERN;
import static com.usersystem.constant.Constants.USERNAME_MAX_LENGTH;
import static com.usersystem.constant.Constants.USERNAME_MIN_LENGTH;
import static com.usersystem.constant.Constants.USERNAME_PATTERN;

/**
 * 用户注册请求数据传输对象
 * 用于接收用户注册时提交的信息
 */
public class RegisterRequest {
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = USERNAME_MIN_LENGTH, max = USERNAME_MAX_LENGTH, message = "用户名长度必须在4-20个字符之间")
    @Pattern(regexp = USERNAME_PATTERN, message = "用户名只能包含字母、数字和下划线")
    private String username;
    
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = PASSWORD_MIN_LENGTH, max = PASSWORD_MAX_LENGTH, message = "密码长度必须在8-32个字符之间")
    @Pattern(regexp = PASSWORD_PATTERN, message = "密码必须包含大小写字母、数字和特殊字符(!@#$%^&*)")
    private String password;
    
    /**
     * 获取用户名
     *
     * @return 用户名
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * 设置用户名
     *
     * @param username 用户名
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * 获取邮箱
     *
     * @return 邮箱
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * 设置邮箱
     *
     * @param email 邮箱
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * 获取密码
     *
     * @return 密码
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * 设置密码
     *
     * @param password 密码
     */
    public void setPassword(String password) {
        this.password = password;
    }
}
