package com.example.notification.kafka;

import com.example.notification.entity.Notification;
import com.example.notification.repo.NotificationRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationRepo notificationRepo;

    @KafkaListener(topics = "order_topic", groupId = "notification-service-group")
    public void consume(String message) {
        System.out.println("📩 Notification Service received: " + message);
        try {
            Notification notification = Notification.builder()
                    .message(message)
                    .status("SENT")
                    .createdAt(LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .build();

            notificationRepo.save(notification);
            System.out.println("✅ Notification saved successfully for: " + message);

        } catch (Exception e) {
            System.err.println("❌ Failed to save notification: " + e.getMessage());
        }
    }
}
