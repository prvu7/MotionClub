package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.NutritionPlanRequest;
import com.motionclub.backend.dto.response.NutritionPlanResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.NutritionPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nutrition/plans")
@RequiredArgsConstructor
public class NutritionPlanController {

    private final NutritionPlanService nutritionPlanService;

    @PostMapping
    public ResponseEntity<NutritionPlanResponse> createPlan(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody NutritionPlanRequest request) {
        NutritionPlanResponse response = nutritionPlanService.createNutritionPlan(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    public ResponseEntity<NutritionPlanResponse> getActivePlan(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        NutritionPlanResponse response = nutritionPlanService.getActivePlan(userDetails.getId());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<NutritionPlanResponse>> getPlanHistory(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<NutritionPlanResponse> response = nutritionPlanService.getNutritionPlanHistory(userDetails.getId());
        return ResponseEntity.ok(response);
    }
}
