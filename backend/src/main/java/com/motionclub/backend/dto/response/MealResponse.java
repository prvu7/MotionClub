package com.motionclub.backend.dto.response;

import com.motionclub.backend.entity.MealType;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MealResponse {
    private Long id;
    private LocalDate logDate;
    private MealType mealType;
    private String foodName;
    private Integer quantity;
    private String unit;
    private Integer calories;
    private Double proteinG;
    private Double carbsG;
    private Double fatG;
    private LocalDateTime loggedAt;
}
