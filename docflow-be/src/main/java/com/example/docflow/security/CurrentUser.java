package com.example.docflow.security;

import com.example.docflow.user.model.User;
import com.example.docflow.user.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    private final UserService userService;

    public CurrentUser(UserService userService) {
        this.userService = userService;
    }

    public String username() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        return authentication.getName();
    }

    public User user() {
        String username = username();
        if (username == null) {
            return null;
        }
        return userService.requireByUsername(username);
    }
}
