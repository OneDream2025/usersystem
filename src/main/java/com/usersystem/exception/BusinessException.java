package com.usersystem.exception;

/**
 * 业务异常类
 * 用于封装业务逻辑中发生的可预期异常，提供统一的异常处理机制
 */
public class BusinessException extends RuntimeException {
    
    /**
     * 构造业务异常，指定异常消息
     *
     * @param message 异常消息
     */
    public BusinessException(String message) {
        super(message);
    }
    
    /**
     * 构造业务异常，指定异常消息和原因
     *
     * @param message 异常消息
     * @param cause 异常原因
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
