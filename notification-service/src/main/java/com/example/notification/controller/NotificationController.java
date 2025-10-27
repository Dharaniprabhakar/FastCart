package com.example.notification.controller;

import com.example.notification.entity.Notification;
import com.example.notification.repo.NotificationRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepo notificationRepo;

    @GetMapping
    public List<Notification> getAllNotifications() {
        return notificationRepo.findAll();
    }
}
