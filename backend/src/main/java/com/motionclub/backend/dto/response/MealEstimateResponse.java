package com.motionclub.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MealEstimateResponse {

    private String query;
    private Integer calories;
    private Double proteinG;
    private Double carbsG;
    private Double fatG;
    private List<EstimatedItem> items;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EstimatedItem {
        private String name;
        private Integer calories;
        private Double proteinG;
        private Double carbsG;
        private Double fatG;
    }
}
