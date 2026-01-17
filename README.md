一个基于 Spring Boot 的非侵入式接口异常告警Demo，通过 AOP 自动捕获 Controller 层异常并发送邮件告警通知。

## 工作流程

### API线程流程
<img src="img/main_flow.png" alt="工作流程图" />

### 异步邮件发送流程
<img src="img/async_flow.png" alt="工作流程图" />

## 功能特性

- 🚀 **非侵入式设计** - 基于 AOP 切面，无需修改业务代码
- 📧 **自动邮件告警** - 异常发生时自动发送邮件通知
- 👤 **开发者定位** - 通过 `@ApiAuthor` 注解标记接口负责人，异常时直接通知对应开发者
- 🔍 **丰富的上下文信息** - 包含请求URI、客户端IP、方法名、请求参数、堆栈信息等
- ⚡ **异步发送** - 使用 `@Async` 异步发送邮件，不阻塞业务流程
- 🎯 **智能过滤** - 自动过滤业务异常（`ApiException`）和参数校验异常，只告警真正的系统异常

## 技术栈

- Java 21
- Spring Boot 3.5.9
- Spring AOP
- Spring Mail

## 快速开始

### 1. 配置邮件服务

修改 `src/main/resources/emailProperties.yaml` 文件：

```yamlapp:
app:
  mail:
    from: your-email@qq.com          # 你的发件邮箱
    password: your-smtp-password      # SMTP密码，需要开启SMTP服务
    default-to: admin@example.com     # 默认收件人
    subject-prefix: [接口异常报警]     # 邮件主题前缀
    app-name: error_alert             # 应用名称
```

### 2. 配置 SMTP 服务器

修改 `src/main/resources/application.yaml` 中的邮件配置：

```yaml
spring:
  mail:
    host: smtp.qq.com                 # SMTP服务器地址
    port: 587                         # SMTP端口
    username: ${app.mail.from}
    password: ${app.mail.password}
```

## 使用方法

### 标记接口负责人

在 Controller 类或方法上添加 `@ApiAuthor` 注解，指定接口负责人的邮箱， 优先级为方法级别 > 类级别。

```java
@RestController
@RequestMapping("/demo")
@ApiAuthor(email = "another@example.com")
public class DemoController {

    @PostMapping("/system-error")
    @ApiAuthor(email = "another@example.com")
    public ApiResp<Void> systemError(Integer param1, String param2) {
        log.info("param1: {}, param2: {}", param1, param2);
        String str = null;
        str.length();
        return ApiResp.success();
    }
}
```

## 目录结构

```
src/main/java/com/alert/error/
├── annotation/
│   └── ApiAuthor.java               # 接口作者注解
├── aspect/
│   └── ExceptionAlertAspect.java    # AOP切面，捕获异常并发送告警邮件
├── common/
│   ├── AlertMailProperties.java     # 邮件配置属性
│   ├── ApiException.java            # 业务异常类
│   ├── ApiResp.java                 # 统一响应格式
│   └── GlobalExceptionHandler.java  # 全局异常处理器
├── config/
│   └── RequestCachingFilter.java    # 获取post请求体过滤器
├── mail/                            # 发送邮件服务
└── test/                            # 异常测试接口
```

