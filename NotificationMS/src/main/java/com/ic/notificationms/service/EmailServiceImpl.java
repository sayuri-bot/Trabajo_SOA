package com.ic.notificationms.service;

import com.ic.notificationms.constants.EmailTemplateConstants;
import com.ic.notificationms.dto.CcEmailRequest;
import com.ic.notificationms.dto.SimpleEmailRequest;
import com.ic.notificationms.exception.EmailSendingException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    @Override
    public void sendSimpleEmail(SimpleEmailRequest request) {
        send(request.to(), null, request.subject(), request.body(), null, null);
    }

    @Override
    public void sendEmailWithCc(CcEmailRequest request) {
        send(request.to(), request.cc(), request.subject(), request.body(), null, null);
    }

    @Override
    public void sendEmailWithAttachment(String to, String subject, String body, MultipartFile attachment) {
        send(to, null, subject, body, attachment.getOriginalFilename(), attachment);
    }

    private void send(String to, List<String> cc, String subject, String body,
                       String attachmentFilename, MultipartFile attachment) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, attachment != null, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            if (cc != null && !cc.isEmpty()) {
                helper.setCc(cc.toArray(new String[0]));
            }
            helper.setSubject(subject);
            helper.setText(EmailTemplateConstants.wrap(body), true);
            if (attachment != null) {
                helper.addAttachment(attachmentFilename, attachment);
            }
            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new EmailSendingException("No se pudo enviar el correo a " + to, ex);
        }
    }
}
