package com.motionclub.backend.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NutritionEstimateModelOutput {

    private boolean recognized;
    private List<Item> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {
        private String name;
        private Integer calories;

        @JsonProperty("protein_g")
        private Double proteinG;

        @JsonProperty("carbs_g")
        private Double carbsG;

        @JsonProperty("fat_g")
        private Double fatG;
    }
}
