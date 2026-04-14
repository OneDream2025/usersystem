package com.usersystem.exception;

/**
 * 业务异常类
 * 所有业务逻辑抛出的异常都应使用此类，禁止直接使用RuntimeException
 */
public class BusinessException extends RuntimeException {
    
    public BusinessException(String message) {
        super(message);
    }
    
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
