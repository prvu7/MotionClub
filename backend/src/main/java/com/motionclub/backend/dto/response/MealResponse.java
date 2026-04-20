package com.motionclub.backend.dto.response;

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
    private String mealType;
    private String foodName;
    private Integer quantity;
    private String unit;
    private Integer calories;
    private Integer proteinG;
    private Integer carbsG;
    private Integer fatG;
    private LocalDateTime loggedAt;
}
