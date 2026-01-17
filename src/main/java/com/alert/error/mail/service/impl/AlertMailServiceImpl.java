package com.alert.error.mail.service.impl;

import com.alert.error.common.AlertMailProperties;
import com.alert.error.mail.dto.EmailInfo;
import com.alert.error.mail.service.AlertMailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertMailServiceImpl implements AlertMailService {

    private final JavaMailSender mailSender;
    private final AlertMailProperties alertMailProperties;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 异步发送告警邮件
     * @param emailInfo
     */
    @Async
    @Override
    public void sendAlertMail(EmailInfo emailInfo) {
        try {
            String mailAddr = getAuthorEmail(emailInfo);
            String subject = String.format("%s %s - 异常告警",
                    alertMailProperties.getSubjectPrefix(),
                    alertMailProperties.getAppName());
            String content = buildContent(emailInfo);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(alertMailProperties.getFrom());
            message.setTo(mailAddr);
            message.setSubject(subject);
            message.setText(content);

            mailSender.send(message);
            log.info("告警邮件发送成功，收件人: {}", mailAddr);
        } catch (Exception e) {
            log.error("告警邮件发送失败", e);
        }
    }

    /**
     * 获取作者邮箱，若未指定则使用默认收件人
     * @param emailInfo
     * @return
     */
    private String getAuthorEmail(EmailInfo emailInfo) {
        if (StringUtils.hasText(emailInfo.getAuthorEmail())) {
            return emailInfo.getAuthorEmail();
        }
        return alertMailProperties.getDefaultTo();
    }

    /**
     * 构建邮件内容
     * @param emailInfo
     * @return
     */
    private String buildContent(EmailInfo emailInfo) {
        StringBuilder sb = new StringBuilder();
        sb.append("================== 系统异常告警 ==================\n\n");

        sb.append("【基本信息】\n");
        sb.append("应用名称: ").append(emailInfo.getAppName()).append("\n");
        sb.append("发生时间: ").append(emailInfo.getOccurTime().format(DATE_FORMATTER)).append("\n");
        sb.append("线程名称: ").append(emailInfo.getThreadName()).append("\n\n");

        sb.append("【接口信息】\n");
        sb.append("请求URI: ").append(emailInfo.getRequestUri()).append("\n");
        sb.append("客户端IP: ").append(emailInfo.getClientIp()).append("\n\n");

        sb.append("【方法信息】\n");
        sb.append("类名: ").append(emailInfo.getClassName()).append("\n");
        sb.append("方法名: ").append(emailInfo.getMethodName()).append("\n\n");

        sb.append("【异常信息】\n");
        sb.append("异常类型: ").append(emailInfo.getExceptionType()).append("\n");
        sb.append("异常消息: ").append(emailInfo.getExceptionMessage()).append("\n\n");

        sb.append("【请求参数】\n");
        if (emailInfo.getRequestParams() != null && !emailInfo.getRequestParams().isEmpty()) {
            emailInfo.getRequestParams().forEach((key, values) -> {
                sb.append(key).append(": ").append(String.join(",", values)).append("\n");
            });
        } else if (emailInfo.getRequestBody() != null) {
            sb.append(emailInfo.getRequestBody()).append("\n");
        } else {
            sb.append("无\n");
        }
        sb.append("\n");

        sb.append("【堆栈信息】\n");
        sb.append(emailInfo.getStackTrace()).append("\n\n");

        sb.append("==================================================\n");
        sb.append("请及时处理！\n");

        return sb.toString();
    }
}
