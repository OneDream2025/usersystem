package com.usersystem.dto;

import javax.validation.constraints.NotBlank;

/**
 * 用户登录请求数据传输对象
 * 用于接收用户登录时提交的凭证信息
 */
public class LoginRequest {
    
    @NotBlank(message = "用户名/邮箱不能为空")
    private String usernameOrEmail;
    
    @NotBlank(message = "密码不能为空")
    private String password;
    
    private boolean rememberMe = false;
    
    /**
     * 获取用户名或邮箱
     *
     * @return 用户名或邮箱
     */
    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }
    
    /**
     * 设置用户名或邮箱
     *
     * @param usernameOrEmail 用户名或邮箱
     */
    public void setUsernameOrEmail(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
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
    
    /**
     * 获取记住我选项
     *
     * @return 是否记住我
     */
    public boolean isRememberMe() {
        return rememberMe;
    }
    
    /**
     * 设置记住我选项
     *
     * @param rememberMe 是否记住我
     */
    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
}
