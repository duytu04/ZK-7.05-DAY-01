package com.example.docflow.web.vm;

import com.example.docflow.web.client.ApiClient;
import com.example.docflow.web.client.dto.CurrentUserDto;
import com.example.docflow.web.client.security.SessionHelper;
import org.zkoss.bind.annotation.Command;
import org.zkoss.bind.annotation.NotifyChange;
import org.zkoss.zk.ui.Executions;

public class LoginVM {

    private String username;
    private String password;
    private String message;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMessage() {
        return message;
    }

    @Command
    @NotifyChange("message")
    public void login() {
        ApiClient client = new ApiClient();
        client.setCredentials(username, password);
        try {
            CurrentUserDto currentUser = client.fetchCurrentUser();
            if (currentUser != null) {
                SessionHelper.setCurrentUser(currentUser, client.getAuthHeader());
                Executions.sendRedirect("/WEB-INF/zul/layout/main.zul");
                return;
            }
            message = "Không thể đăng nhập. Vui lòng kiểm tra.";
        } catch (Exception ex) {
            message = "Đăng nhập thất bại: " + ex.getMessage();
        }
    }
}
