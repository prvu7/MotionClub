package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.UserUpdateRequest;
import com.motionclub.backend.dto.response.UserResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        UserResponse response = userService.getCurrentUser(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody UserUpdateRequest request) {
        UserResponse response = userService.updateCurrentUser(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteCurrentUser(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        userService.deleteCurrentUser(userDetails.getId());
        return ResponseEntity.noContent().build();
    }
}
