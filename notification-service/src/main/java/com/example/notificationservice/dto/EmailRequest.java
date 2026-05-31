package com.example.notificationservice.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmailRequest {
    @NotBlank(message = "Email получателя обязателен")
    @Email(message = "Неверный формат email")
    private String to;

    @NotBlank(message = "Тема письма обязательна")
    private String subject;

    @NotBlank(message = "Тело письма обязательно")
    private String body;
}