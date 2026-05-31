package com.example.notificationservice.controller;


import com.example.notificationservice.dto.EmailRequest;
import com.example.notificationservice.service.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
public class EmailController {

    private final EmailService emailService;

    @PostMapping("/send")
    public ResponseEntity<Void> sendEmail(@Valid @RequestBody EmailRequest request) {
        emailService.sendCustomEmail(
                request.getTo(),
                request.getSubject(),
                request.getBody()
        );
        return ResponseEntity.ok().build();
    }

    @PostMapping("/send-creation")
    public ResponseEntity<Void> sendCreationEmail(@RequestParam String to, @RequestParam String name) {
        emailService.sendCreationEmail(to, name);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/send-deletion")
    public ResponseEntity<Void> sendDeletionEmail(@RequestParam String to, @RequestParam String name) {
        emailService.sendDeletionEmail(to, name);
        return ResponseEntity.ok().build();
    }
}