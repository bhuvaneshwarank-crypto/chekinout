package com.checkinout.CheckInOut.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender emailSender;

    public void sendEmailWithAttachment(String to, String cc, String subject, String text, ByteArrayInputStream attachment, String attachmentName) {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(parseRecipients(to));
            if (cc != null && !cc.trim().isEmpty()) {
                helper.setCc(parseRecipients(cc));
            }
            helper.setSubject(subject);
            helper.setText(text);

            ByteArrayResource resource = new ByteArrayResource(attachment.readAllBytes());
            helper.addAttachment(attachmentName, resource);

            emailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }

    public void sendEmailWithAttachment(String to, String subject, String text, ByteArrayInputStream attachment, String attachmentName) {
        sendEmailWithAttachment(to, null, subject, text, attachment, attachmentName);
    }

    private String[] parseRecipients(String recipients) {
        return recipients.split("\\s*,\\s*");
    }
}
