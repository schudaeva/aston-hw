package com.example.notificationservice.consumer;

import com.example.notificationservice.dto.UserEvent;
import com.example.notificationservice.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.*;

@SpringBootTest
@Testcontainers
@DirtiesContext
class UserEventConsumerTest {

    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.kafka.producer.value-serializer",
                () -> "org.springframework.kafka.support.serializer.JsonSerializer");
        registry.add("spring.kafka.consumer.value-deserializer",
                () -> "org.springframework.kafka.support.serializer.JsonDeserializer");
        registry.add("spring.kafka.consumer.properties.spring.json.trusted.packages", () -> "*");
        registry.add("spring.kafka.consumer.properties.spring.json.type.mapping",
                () -> "user-event:com.example.notificationservice.dto.UserEvent");
    }

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockBean
    private EmailService emailService;

    @BeforeEach
    void setUp() throws Exception {
        try {
            kafkaTemplate.send("user-events", "init", "init").get(5, TimeUnit.SECONDS);
            kafkaTemplate.flush();
            Thread.sleep(500);
        } catch (Exception ignored) {
        }
        reset(emailService);
    }

    @Test
    void consumeUserEvent_ShouldSendCreationEmail_WhenCreateEventReceived() throws Exception {
        UserEvent event = new UserEvent(
                "CREATE",
                1L,
                "user@example.com",
                "Test User",
                LocalDateTime.now()
        );

        kafkaTemplate.send("user-events", event.getUserEmail(), event).get(5, TimeUnit.SECONDS);

        await().atMost(10, TimeUnit.SECONDS)
                .untilAsserted(() ->
                        verify(emailService, times(1))
                                .sendCreationEmail(eq("user@example.com"), eq("Test User"))
                );
    }

    @Test
    void consumeUserEvent_ShouldSendDeletionEmail_WhenDeleteEventReceived() throws Exception {
        UserEvent event = new UserEvent(
                "DELETE",
                1L,
                "user@example.com",
                "Test User",
                LocalDateTime.now()
        );

        kafkaTemplate.send("user-events", event.getUserEmail(), event).get(5, TimeUnit.SECONDS);

        await().atMost(10, TimeUnit.SECONDS)
                .untilAsserted(() ->
                        verify(emailService, times(1))
                                .sendDeletionEmail(eq("user@example.com"), eq("Test User"))
                );
    }

    @Test
    void consumeUserEvent_ShouldIgnoreUnknownEventType() throws Exception {
        UserEvent event = new UserEvent(
                "UNKNOWN",
                1L,
                "user@example.com",
                "Test User",
                LocalDateTime.now()
        );

        kafkaTemplate.send("user-events", event.getUserEmail(), event).get(5, TimeUnit.SECONDS);

        await().atMost(5, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    verify(emailService, never()).sendCreationEmail(anyString(), anyString());
                    verify(emailService, never()).sendDeletionEmail(anyString(), anyString());
                });
    }
}