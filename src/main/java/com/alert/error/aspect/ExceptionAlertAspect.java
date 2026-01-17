package com.alert.error.aspect;

import com.alert.error.annotation.ApiAuthor;
import com.alert.error.common.AlertMailProperties;
import com.alert.error.common.ApiException;
import com.alert.error.mail.dto.EmailInfo;
import com.alert.error.mail.service.AlertMailService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 异常告警切面
 * 非侵入式AOP，拦截Controller层异常并发送邮件告警
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class ExceptionAlertAspect {

    private final AlertMailService alertMailService;
    private final AlertMailProperties alertMailProperties;

    /**
     * 切点：拦截所有Controller层的方法
     */
    @Pointcut("execution(* com.alert.error.*.controller..*.*(..))")
    public void controllerPointcut() {
    }

    /**
     * 异常通知：发送告警邮件
     * @param joinPoint
     * @param ex
     */
    @AfterThrowing(pointcut = "controllerPointcut()", throwing = "ex")
    public void handleException(JoinPoint joinPoint, Exception ex) {
        try {
            // 业务异常和运行时异常不发送告警邮件
            if (ex instanceof ApiException || ex instanceof MethodArgumentNotValidException) {
                log.debug("not sending alert email for exception: {}", ex.getClass().getName());
                return;
            }
            log.info("捕获到异常，开始收集上下文并发送告警邮件...");
            EmailInfo emailInfo = buildEmailInfo(joinPoint, ex);
            alertMailService.sendAlertMail(emailInfo);
        } catch (Exception e) {
            log.error("处理异常告警时发生错误", e);
        }
    }

    private EmailInfo buildEmailInfo(JoinPoint joinPoint, Exception ex) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Class<?> targetClass = joinPoint.getTarget().getClass();

        // 获取HttpServletRequest
        HttpServletRequest request = getHttpServletRequest();

        // 获取接口作者信息
        ApiAuthor apiAuthor = getApiAuthor(method, targetClass);

        return new EmailInfo()
                .setAuthorEmail(apiAuthor.email())
                .setAppName(alertMailProperties.getAppName())
                .setOccurTime(LocalDateTime.now())
                .setThreadName(Thread.currentThread().getName())
                .setRequestUri(request != null ? request.getRequestURI() : "")
                .setClientIp(getClientIp(request))
                .setClassName(targetClass.getName())
                .setMethodName(method.getName())
                .setExceptionType(ex.getClass().getName())
                .setExceptionMessage(ex.getMessage())
                .setStackTrace(getStackTrace(ex))
                .setRequestParams(request != null ? request.getParameterMap() : null)
                .setRequestBody(getRequestBody(request));
    }

    /**
     * 获取当前的HttpServletRequest
     * @return
     */
    private HttpServletRequest getHttpServletRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                return attributes.getRequest();
            }
        } catch (Exception e) {
            log.warn("获取HttpServletRequest失败", e);
        }
        return null;
    }

    /**
     * 获取接口作者信息，优先级：方法级别 > 类级别
     *
     * @param method
     * @param targetClass
     * @return
     */
    private ApiAuthor getApiAuthor(Method method, Class<?> targetClass) {
        ApiAuthor apiAuthor = method.getAnnotation(ApiAuthor.class);
        if (apiAuthor != null) {
            return apiAuthor;
        }

        return targetClass.getAnnotation(ApiAuthor.class);
    }

    /**
     * 获取客户端IP地址
     *
     * @param request
     * @return
     */
    private String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }

        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // 如果通过代理获取到多个IP，取第一个非unknown的IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }


    /**
     * 获取异常的完整堆栈信息
     *
     * @param e
     * @return
     */
    private String getStackTrace(Exception e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }

    /**
     * 获取POST请求的JSON请求体
     * @param request
     * @return
     */
    private String getRequestBody(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        String contentType = request.getContentType();
        if (contentType == null || !contentType.contains("application/json")) {
            return null;
        }

        try {
            if (request instanceof ContentCachingRequestWrapper) {
                ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) request;
                byte[] content = wrapper.getContentAsByteArray();
                if (content.length > 0) {
                    return new String(content, wrapper.getCharacterEncoding());
                }
            }
            return null;
        } catch (Exception e) {
            log.warn("获取请求体失败", e);
            return null;
        }
    }
}
