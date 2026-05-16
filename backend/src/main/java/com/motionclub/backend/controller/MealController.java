package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.MealRequest;
import com.motionclub.backend.dto.response.MealResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.MealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/meals")
@RequiredArgsConstructor
public class MealController {

    private final MealService mealService;

    @PostMapping
    public ResponseEntity<MealResponse> logMeal(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody MealRequest request) {
        MealResponse response = mealService.logMeal(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<List<MealResponse>> getMealsByDate(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<MealResponse> response = mealService.getMealsByDate(userDetails.getId(), date);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{mealId}")
    public ResponseEntity<MealResponse> updateMeal(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long mealId,
            @Valid @RequestBody MealRequest request) {
        MealResponse response = mealService.updateMeal(userDetails.getId(), mealId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{mealId}")
    public ResponseEntity<Void> deleteMeal(@AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long mealId) {
        mealService.deleteMeal(userDetails.getId(), mealId);
        return ResponseEntity.noContent().build();
    }
}
