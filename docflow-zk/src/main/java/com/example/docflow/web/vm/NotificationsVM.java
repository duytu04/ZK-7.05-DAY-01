package com.example.docflow.web.vm;

import com.example.docflow.web.client.ApiClient;
import com.example.docflow.web.client.dto.NotificationDto;
import com.example.docflow.web.client.security.SessionHelper;
import org.zkoss.bind.annotation.BindingParam;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.util.Clients;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class NotificationsVM {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private List<NotificationDto> notifications = new ArrayList<>();

    @Init
    public void init() {
        loadNotifications();
    }

    public List<NotificationDto> getNotifications() {
        return notifications;
    }

    public String format(NotificationDto notification) {
        if (notification.getCreatedAt() == null) {
            return "";
        }
        return notification.getCreatedAt().format(formatter);
    }

    @Command
    @NotifyChange("notifications")
    public void refresh() {
        loadNotifications();
    }

    @Command
    @NotifyChange("notifications")
    public void markRead(@BindingParam("notification") NotificationDto notification) {
        String auth = SessionHelper.getAuthHeader();
        if (auth == null) {
            Executions.sendRedirect("/index.zul");
            return;
        }
        ApiClient client = new ApiClient();
        client.setAuthHeader(auth);
        client.markNotificationRead(notification.getId());
        Clients.showNotification("Đã đánh dấu đọc", "info", null, null, 2000);
        loadNotifications();
    }

    private void loadNotifications() {
        String auth = SessionHelper.getAuthHeader();
        if (auth == null) {
            Executions.sendRedirect("/index.zul");
            return;
        }
        ApiClient client = new ApiClient();
        client.setAuthHeader(auth);
        notifications = client.notifications();
    }
}
