package com.motionclub.backend.service;

import com.motionclub.backend.client.GeminiClient;
import com.motionclub.backend.client.dto.NutritionEstimateModelOutput;
import com.motionclub.backend.dto.response.MealEstimateResponse;
import com.motionclub.backend.dto.response.MealEstimateResponse.EstimatedItem;
import com.motionclub.backend.exception.UnrecognizedFoodException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MacroEstimationService {

    private final GeminiClient  geminiClient;

    public MealEstimateResponse estimate(String query) {
        NutritionEstimateModelOutput modelOutput = geminiClient.estimateNutrition(query);

        if (!modelOutput.isRecognized() || modelOutput.getItems() == null || modelOutput.getItems().isEmpty()) {
            throw new UnrecognizedFoodException("Could not identify any food items in the query. " + "Try rewrite or enter macros manually");
        }

        List<NutritionEstimateModelOutput.Item> items = modelOutput.getItems();

        int totalCalories = 0;
        double totalProtein = 0.0;
        double totalCarbs = 0.0;
        double totalFat = 0.0;

        for (NutritionEstimateModelOutput.Item item : items) {
            totalCalories += nullSafeInt(item.getCalories());
            totalProtein += nullSafeDouble(item.getProteinG());
            totalCarbs += nullSafeDouble(item.getCarbsG());
            totalFat += nullSafeDouble(item.getFatG());
        }

        List<MealEstimateResponse.EstimatedItem> mappedItems = items.stream()
                .map(this::mapItem)
                .toList();

        return MealEstimateResponse.builder()
                .query(query)
                .calories(totalCalories)
                .proteinG(roundOneDecimal(totalProtein))
                .carbsG(roundOneDecimal(totalCarbs))
                .fatG(roundOneDecimal(totalFat))
                .items(mappedItems)
                .build();
    }

    private EstimatedItem mapItem(NutritionEstimateModelOutput.Item item) {
        return EstimatedItem.builder()
                .name(item.getName())
                .calories(nullSafeInt(item.getCalories()))
                .proteinG(roundOneDecimal(nullSafeDouble(item.getProteinG())))
                .carbsG(roundOneDecimal(nullSafeDouble(item.getCarbsG())))
                .fatG(roundOneDecimal(nullSafeDouble(item.getFatG())))
                .build();
    }

    private int nullSafeInt(Integer value) {
        return value != null ? value : 0;
    }

    private double nullSafeDouble(Double value) {
        return value != null ? value : 0.0;
    }

    private Double roundOneDecimal(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
