package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.UserUpdateRequest;
import com.motionclub.backend.dto.response.UserResponse;
import com.motionclub.backend.entity.User;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {
        User user = findUserOrThrow(userId);
        return mapToResponse(user);
    }

    @Transactional
    public UserResponse updateCurrentUser(Long userId, UserUpdateRequest request) {
        User user = findUserOrThrow(userId);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        return mapToResponse(user);
    }

    @Transactional
    public void deleteCurrentUser(Long userId) {
        User user = findUserOrThrow(userId);
        userRepository.delete(user);
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .emailVerified(user.isEmailVerified())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
