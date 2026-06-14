package com.example.demo.dto;

import lombok.Builder;
import lombok.Data;
import org.springframework.hateoas.RepresentationModel;
import java.time.LocalDateTime;

@Data
@Builder
public class UserResponseDto extends RepresentationModel<UserResponseDto> {
    private Long id;
    private String name;
    private String email;
    private int age;
    private LocalDateTime createdAt;
}