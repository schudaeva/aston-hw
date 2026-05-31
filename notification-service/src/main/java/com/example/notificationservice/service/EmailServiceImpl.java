package com.example.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendCreationEmail(String to, String name) {
        System.out.println(">>> [TEST] sendCreationEmail CALLED! to=" + to + ", name=" + name);
        log.info("📧 sendCreationEmail called with to={}, name={}", to, name);
        log.info("Sending creation email to: {}", to);
        String subject = "Добро пожаловать! Ваш аккаунт создан";
        String body = "Здравствуйте, " + name + "!\n\nВаш аккаунт на сайте был успешно создан.";
        sendEmail(to, subject, body);
    }

    @Override
    public void sendDeletionEmail(String to, String name) {
        log.info("Sending deletion email to: {}", to);
        String subject = "Ваш аккаунт был удалён";
        String body = "Здравствуйте, " + name + "!\n\nВаш аккаунт на сайте был удалён.";
        sendEmail(to, subject, body);
    }

    @Override
    public void sendCustomEmail(String to, String subject, String body) {
        log.info("Sending custom email to: {}", to);
        sendEmail(to, subject, body);
    }

    private void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("noreply@test.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        try {
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}