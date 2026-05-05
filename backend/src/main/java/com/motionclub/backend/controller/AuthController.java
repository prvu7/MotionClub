package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.GoogleAuthRequest;
import com.motionclub.backend.dto.request.LoginRequest;
import com.motionclub.backend.dto.request.RegisterRequest;
import com.motionclub.backend.dto.response.JwtResponse;
import com.motionclub.backend.service.AuthService;
import com.motionclub.backend.service.GoogleTokenVerifier;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest request) {
        try {
            authService.registerUser(request);
            return ResponseEntity.ok(Map.of("message", "User registered successfully!"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginRequest request) {
        JwtResponse response = authService.authenticateUser(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleAuth(@Valid @RequestBody GoogleAuthRequest request) {
        try {
            JwtResponse response = authService.authenticateWithGoogle(request);
            return ResponseEntity.ok(response);
        } catch (GoogleTokenVerifier.GoogleTokenVerificationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", safeMessage(e)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", safeMessage(e)));
        }
    }

    private String safeMessage(Throwable e) {
        String msg = e.getMessage();
        return msg != null ? msg : e.getClass().getSimpleName();
    }
}
