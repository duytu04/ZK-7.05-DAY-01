package com.example.docflow.web.vm;

import com.example.docflow.web.client.dto.CurrentUserDto;
import com.example.docflow.web.client.security.SessionHelper;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.Init;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.Executions;

public class MainLayoutVM {

    private CurrentUserDto currentUser;
    private String contentUri;

    @Init
    public void init() {
        this.currentUser = SessionHelper.getCurrentUser();
        if (this.currentUser == null) {
            Executions.sendRedirect("/index.zul");
            return;
        }
        this.contentUri = "/WEB-INF/zul/dashboard/dashboard.zul";
    }

    public CurrentUserDto getCurrentUser() {
        return currentUser;
    }

    public String getContentUri() {
        return contentUri;
    }

    @Command
    @NotifyChange("contentUri")
    public void navigate(String view) {
        switch (view) {
            case "dashboard" -> contentUri = "/WEB-INF/zul/dashboard/dashboard.zul";
            case "documents" -> contentUri = "/WEB-INF/zul/documents/document-list.zul";
            case "document-form" -> contentUri = "/WEB-INF/zul/documents/document-form.zul";
            case "notifications" -> contentUri = "/WEB-INF/zul/notifications/notifications.zul";
            default -> contentUri = "/WEB-INF/zul/dashboard/dashboard.zul";
        }
    }

    @Command
    public void logout() {
        SessionHelper.clear();
        Executions.sendRedirect("/index.zul");
    }
}
