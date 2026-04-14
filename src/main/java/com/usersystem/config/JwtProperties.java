package com.usersystem.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT配置属性类
 * 从配置文件中读取JWT相关的配置参数
 */
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    
    private String secret;
    private Long expiration;
    private Long rememberMeExpiration;
    
    /**
     * 获取JWT密钥
     *
     * @return 密钥字符串
     */
    public String getSecret() {
        return secret;
    }
    
    /**
     * 设置JWT密钥
     *
     * @param secret 密钥字符串
     */
    public void setSecret(String secret) {
        this.secret = secret;
    }
    
    /**
     * 获取令牌过期时间
     *
     * @return 过期时间（毫秒）
     */
    public Long getExpiration() {
        return expiration;
    }
    
    /**
     * 设置令牌过期时间
     *
     * @param expiration 过期时间（毫秒）
     */
    public void setExpiration(Long expiration) {
        this.expiration = expiration;
    }
    
    /**
     * 获取记住我令牌过期时间
     *
     * @return 过期时间（毫秒）
     */
    public Long getRememberMeExpiration() {
        return rememberMeExpiration;
    }
    
    /**
     * 设置记住我令牌过期时间
     *
     * @param rememberMeExpiration 过期时间（毫秒）
     */
    public void setRememberMeExpiration(Long rememberMeExpiration) {
        this.rememberMeExpiration = rememberMeExpiration;
    }
}
