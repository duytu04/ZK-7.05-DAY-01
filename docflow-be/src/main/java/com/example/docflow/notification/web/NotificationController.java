package com.example.docflow.notification.web;

import com.example.docflow.notification.model.Notification;
import com.example.docflow.notification.service.NotificationService;
import com.example.docflow.security.CurrentUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final CurrentUser currentUser;

    public NotificationController(NotificationService notificationService, CurrentUser currentUser) {
        this.notificationService = notificationService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<NotificationDto> myNotifications() {
        String username = currentUser.username();
        List<Notification> notifications = notificationService.findNotifications(username);
        return notifications.stream().map(this::toDto).collect(Collectors.toList());
    }

    @PostMapping("/{id}/read")
    public void markRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
    }

    private NotificationDto toDto(Notification notification) {
        NotificationDto dto = new NotificationDto();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());
        dto.setReadFlag(notification.isReadFlag());
        dto.setCreatedAt(notification.getCreatedAt());
        return dto;
    }
}
