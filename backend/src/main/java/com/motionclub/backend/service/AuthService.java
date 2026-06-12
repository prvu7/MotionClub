package com.motionclub.backend.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.motionclub.backend.dto.request.GoogleAuthRequest;
import com.motionclub.backend.dto.request.LoginRequest;
import com.motionclub.backend.dto.request.RegisterRequest;
import com.motionclub.backend.dto.response.JwtResponse;
import com.motionclub.backend.entity.Role;
import com.motionclub.backend.entity.User;
import com.motionclub.backend.exception.ConflictException;
import com.motionclub.backend.repository.UserRepository;
import com.motionclub.backend.security.jwt.JwtUtils;
import com.motionclub.backend.security.services.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final GoogleTokenVerifier googleTokenVerifier;

    @Transactional
    public JwtResponse registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email is already in use!");
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(Role.ROLE_USER)
                .isActive(true)
                .build();
        User saved = userRepository.save(user);

        UserDetailsImpl userDetails = UserDetailsImpl.build(saved);
        String jwt = jwtUtils.generateTokenFromUserDetails(userDetails);
        return buildJwtResponse(jwt, userDetails);
    }

    public JwtResponse authenticateUser(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return buildJwtResponse(jwt, userDetails);
    }

    @Transactional
    public JwtResponse authenticateWithGoogle(GoogleAuthRequest request) {
        GoogleIdToken.Payload payload = googleTokenVerifier.verify(request.getIdToken());

        String googleId = payload.getSubject();
        String email = payload.getEmail();
        String firstName = (String) payload.get("given_name");
        String lastName = (String) payload.get("family_name");
        Boolean emailVerified = payload.getEmailVerified();

        if (email == null || googleId == null) {
            throw new RuntimeException("Google token did not contain required fields");
        }

        User user = userRepository.findByGoogleId(googleId)
                .orElseGet(() -> userRepository.findByEmail(email)
                        .map(existing -> linkGoogleToExistingUser(existing, googleId))
                        .orElseGet(() -> createGoogleUser(googleId, email, firstName, lastName, emailVerified)));

        UserDetailsImpl userDetails = UserDetailsImpl.build(user);
        String jwt = jwtUtils.generateTokenFromUserDetails(userDetails);
        return buildJwtResponse(jwt, userDetails);
    }

    private User linkGoogleToExistingUser(User existing, String googleId) {
        existing.setGoogleId(googleId);
        existing.setEmailVerified(true);
        return userRepository.save(existing);
    }

    private User createGoogleUser(String googleId, String email, String firstName, String lastName, Boolean emailVerified) {
        String safeFirstName = (firstName != null && !firstName.isBlank()) ? firstName : "UserFirstName";
        String safeLastName = (lastName != null && !lastName.isBlank()) ? lastName : "UserLastName";

        User user = User.builder()
                .email(email)
                .passwordHash(null)
                .googleId(googleId)
                .firstName(safeFirstName)
                .lastName(safeLastName)
                .role(Role.ROLE_USER)
                .emailVerified(Boolean.TRUE.equals(emailVerified))
                .isActive(true)
                .build();
        return userRepository.save(user);
    }

    private JwtResponse buildJwtResponse(String jwt, UserDetailsImpl userDetails) {
        return JwtResponse.builder()
                .token(jwt)
                .id(userDetails.getId())
                .email(userDetails.getEmail())
                .firstName(userDetails.getFirstName())
                .lastName(userDetails.getLastName())
                .role(userDetails.getAuthorities().iterator().next().getAuthority())
                .build();
    }
}
