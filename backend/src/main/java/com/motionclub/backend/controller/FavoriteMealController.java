package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.FavoriteMealRequest;
import com.motionclub.backend.dto.response.FavoriteMealResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.FavoriteMealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorite-meals")
@RequiredArgsConstructor
public class FavoriteMealController {

    private final FavoriteMealService favoriteMealService;

    @GetMapping
    public ResponseEntity<List<FavoriteMealResponse>> listFavorites(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(favoriteMealService.listFavorites(userDetails.getId()));
    }

    @PostMapping
    public ResponseEntity<FavoriteMealResponse> addFavorite(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody FavoriteMealRequest request) {
        return ResponseEntity.ok(favoriteMealService.addFavorite(userDetails.getId(), request));
    }

    @DeleteMapping("/{favoriteId}")
    public ResponseEntity<Void> deleteFavorite(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long favoriteId) {
        favoriteMealService.deleteFavorite(userDetails.getId(), favoriteId);
        return ResponseEntity.noContent().build();
    }
}
