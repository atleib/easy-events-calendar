package com.easyevents.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "Please enter a username") String username,
            @NotBlank(message = "Please enter a password") String password) {
    }

    public record RegisterRequest(
            @NotBlank @Size(min = 3, max = 50)
            @Pattern(regexp = "^[A-Za-z0-9_.-]+$", message = "Username may only contain letters, numbers, . _ -")
            String username,
            @NotBlank @Size(min = 8, max = 100, message = "Password must be at least 8 characters") String password,
            @NotBlank(message = "Please enter your name") @Size(max = 100) String displayName,
            @NotBlank(message = "Please enter an email") @Email @Size(max = 255) String email) {
    }

    public record UserResponse(String username, String displayName, String email) {
    }

    public record AuthResponse(String token, UserResponse user) {
    }
}
