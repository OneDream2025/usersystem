package com.usersystem.exception;

/**
 * 业务异常类
 * 用于封装业务逻辑错误，替代直接抛出RuntimeException
 */
public class BusinessException extends RuntimeException {

    /**
     * 构造业务异常
     *
     * @param message 异常消息
     */
    public BusinessException(String message) {
        super(message);
    }

    /**
     * 构造业务异常
     *
     * @param message 异常消息
     * @param cause 原始异常
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
