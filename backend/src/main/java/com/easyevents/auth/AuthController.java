package com.easyevents.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.easyevents.auth.AuthDtos.AuthResponse;
import com.easyevents.auth.AuthDtos.LoginRequest;
import com.easyevents.auth.AuthDtos.RegisterRequest;
import com.easyevents.auth.AuthDtos.UserResponse;
import com.easyevents.user.AppUser;
import com.easyevents.user.AppUserRepository;

import jakarta.validation.Valid;

/** Replaces WelcomePageController (login) and NewUserController (sign up). */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;

    public AuthController(AppUserRepository users, PasswordEncoder passwordEncoder, TokenService tokens) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        String username = req.username().trim();
        if (users.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists");
        }
        AppUser user = users.save(new AppUser(
                username,
                passwordEncoder.encode(req.password()),
                req.displayName().trim(),
                req.email().trim()));
        return toResponse(user);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        AppUser user = users.findByUsername(req.username().trim())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid login credentials"));
        return toResponse(user);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return users.findByUsername(jwt.getSubject())
                .map(AuthController::toUser)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private AuthResponse toResponse(AppUser user) {
        return new AuthResponse(tokens.issue(user), toUser(user));
    }

    private static UserResponse toUser(AppUser u) {
        return new UserResponse(u.getUsername(), u.getDisplayName(), u.getEmail());
    }
}
