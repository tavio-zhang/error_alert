package com.alert.error.common;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.mail")
public class AlertMailProperties {

    private String from;

    private String defaultTo;

    private String subjectPrefix = "[系统告警]";

    private String appName = "error_alert";
}
