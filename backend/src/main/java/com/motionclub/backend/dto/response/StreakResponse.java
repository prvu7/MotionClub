package com.motionclub.backend.dto.response;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreakResponse {
    private Integer currentStreak;
    private Integer longestStreak;
    private Integer totalPerfectDays;
    private LocalDate lastPerfectDate;
    private boolean trainingLogged;
    private boolean nutritionLogged;
    private boolean sleepLogged;
    private boolean doseLogged;
    private boolean isTodayCompleted;
}
