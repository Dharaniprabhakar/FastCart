package com.example.notification.controller;

import com.example.notification.entity.Notification;
import com.example.notification.repo.NotificationRepo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "View notifications generated from Kafka order events")
public class NotificationController {

    private final NotificationRepo notificationRepo;

    @GetMapping
    @Operation(summary = "Get all notifications", description = "Returns all notification records stored when order events were received")
    public List<Notification> getAllNotifications() {
        return notificationRepo.findAll();
    }
}
