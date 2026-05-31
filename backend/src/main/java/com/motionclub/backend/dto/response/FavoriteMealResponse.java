package com.motionclub.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteMealResponse {
    private Long id;
    private String foodName;
    private Integer calories;
    private Double proteinG;
    private Double carbsG;
    private Double fatG;
    private LocalDateTime createdAt;
}
