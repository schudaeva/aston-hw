package com.example.notificationservice.service;

public interface EmailService {
    void sendCreationEmail(String to, String name);
    void sendDeletionEmail(String to, String name);
    void sendCustomEmail(String to, String subject, String body);
}