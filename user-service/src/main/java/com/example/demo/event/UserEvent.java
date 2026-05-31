package com.example.demo.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {
    private String eventType;     // "CREATE" или "DELETE"
    private Long userId;
    private String userEmail;
    private String userName;
    private LocalDateTime timestamp;
}