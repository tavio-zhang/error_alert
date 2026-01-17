package com.alert.error.mail.dto;

import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Accessors(chain = true)
@ToString
public class EmailInfo {

    private String authorEmail; // 作者邮箱

    private String appName; // 应用名称

    private LocalDateTime occurTime;// 发生时间

    private String threadName;// 线程名称

    private String requestUri;// 请求URI

    private String clientIp; // 客户端IP地址

    private String className; // 类名

    private String methodName; // 方法名

    private String exceptionType; // 异常类型

    private String exceptionMessage;// 异常信息

    private Map<String, String[]> requestParams; // 请求参数, 表单提交参数

    private String requestBody; // POST请求体（JSON）

    private String stackTrace; // 堆栈信息
}
