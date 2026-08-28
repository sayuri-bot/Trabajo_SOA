package com.ic.notificationms.service;

import com.ic.notificationms.dto.CcEmailRequest;
import com.ic.notificationms.dto.SimpleEmailRequest;
import org.springframework.web.multipart.MultipartFile;

public interface EmailService {

    void sendSimpleEmail(SimpleEmailRequest request);

    void sendEmailWithCc(CcEmailRequest request);

    void sendEmailWithAttachment(String to, String subject, String body, MultipartFile attachment);
}
