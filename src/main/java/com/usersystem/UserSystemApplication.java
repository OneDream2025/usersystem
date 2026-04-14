package com.usersystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 用户系统应用启动类
 * 用户登录注册系统的Spring Boot入口
 */
@SpringBootApplication
public class UserSystemApplication {

    /**
     * 应用入口方法
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(UserSystemApplication.class, args);
    }
}
