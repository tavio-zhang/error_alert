package com.alert.error.annotation;

import java.lang.annotation.*;

/**
 * 自定义注解：标注Controller接口的作者
 * 用于异常告警时发送邮件给对应的开发者
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ApiAuthor {
    /**
     * API 开发者邮箱
     */
    String email();
}
