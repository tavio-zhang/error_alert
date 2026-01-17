package com.alert.error.mail.service;

import com.alert.error.mail.dto.EmailInfo;

public interface AlertMailService {

    void sendAlertMail(EmailInfo emailInfo);
}
