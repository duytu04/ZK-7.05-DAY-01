package com.example.docflow.security;

import com.example.docflow.user.model.User;
import com.example.docflow.user.model.UserRole;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final CurrentUser currentUser;

    public AuthController(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    @GetMapping("/me")
    public CurrentUserResponse me() {
        User user = currentUser.user();
        if (user == null) {
            return null;
        }
        return new CurrentUserResponse(user.getId(), user.getUsername(), user.getFullName(), user.getRole());
    }

    public record CurrentUserResponse(Long id, String username, String fullName, UserRole role) {
    }
}
