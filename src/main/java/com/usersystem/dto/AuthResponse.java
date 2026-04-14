package com.usersystem.dto;

/**
 * 认证响应数据传输对象
 * 用于返回用户认证成功后的令牌和用户信息
 */
public class AuthResponse {
    
    private String token;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private String username;
    private String email;
    
    /**
     * 默认构造函数
     */
    public AuthResponse() {
    }
    
    /**
     * 构造认证响应
     *
     * @param token JWT令牌
     * @param expiresIn 过期时间（毫秒）
     * @param username 用户名
     * @param email 邮箱
     */
    public AuthResponse(String token, Long expiresIn, String username, String email) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.username = username;
        this.email = email;
    }
    
    /**
     * 获取JWT令牌
     *
     * @return JWT令牌
     */
    public String getToken() {
        return token;
    }
    
    /**
     * 设置JWT令牌
     *
     * @param token JWT令牌
     */
    public void setToken(String token) {
        this.token = token;
    }
    
    /**
     * 获取令牌类型
     *
     * @return 令牌类型
     */
    public String getTokenType() {
        return tokenType;
    }
    
    /**
     * 设置令牌类型
     *
     * @param tokenType 令牌类型
     */
    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }
    
    /**
     * 获取过期时间
     *
     * @return 过期时间（毫秒）
     */
    public Long getExpiresIn() {
        return expiresIn;
    }
    
    /**
     * 设置过期时间
     *
     * @param expiresIn 过期时间（毫秒）
     */
    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }
    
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
}
