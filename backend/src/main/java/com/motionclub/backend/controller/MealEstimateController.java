package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.MealEstimateRequest;
import com.motionclub.backend.dto.response.MealEstimateResponse;
import com.motionclub.backend.service.MacroEstimationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/meals/estimate")
@RequiredArgsConstructor
public class MealEstimateController {

    private final MacroEstimationService macroEstimationService;

    @PostMapping
    public ResponseEntity<MealEstimateResponse> estimateMacros(@Valid @RequestBody MealEstimateRequest mealEstimateRequest){
        MealEstimateResponse response = macroEstimationService.estimate(mealEstimateRequest.getQuery());
        return ResponseEntity.ok(response);
    }
}
