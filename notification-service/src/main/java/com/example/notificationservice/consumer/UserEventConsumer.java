package com.example.notificationservice.consumer;


import com.example.notificationservice.dto.UserEvent;
import com.example.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventConsumer {

    private final EmailService emailService;

    @KafkaListener(topics = "${kafka.topic.user-events:user-events}",
            groupId = "${spring.kafka.consumer.group-id:notification-group}")
    public void consumeUserEvent(UserEvent event) {
        log.info("Received user event from Kafka: {}", event);

        try {
            switch (event.getEventType()) {
                case "CREATE":
                    emailService.sendCreationEmail(event.getUserEmail(), event.getUserName());
                    break;
                case "DELETE":
                    emailService.sendDeletionEmail(event.getUserEmail(), event.getUserName());
                    break;
                default:
                    log.warn("Unknown event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Failed to process user event: {}", e.getMessage());
        }
    }
}