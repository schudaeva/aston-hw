package com.example.notificationservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailServiceImpl emailService;

    @Test
    void sendCreationEmail_ShouldSendEmail_WhenValidData() {
        String to = "user@example.com";
        String name = "Test User";

        emailService.sendCreationEmail(to, name);

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendDeletionEmail_ShouldSendEmail_WhenValidData() {
        String to = "user@example.com";
        String name = "Test User";

        emailService.sendDeletionEmail(to, name);

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }

    @Test
    void sendCustomEmail_ShouldSendEmail_WhenValidData() {
        String to = "user@example.com";
        String subject = "Test Subject";
        String body = "Test Body";

        emailService.sendCustomEmail(to, subject, body);

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }
}