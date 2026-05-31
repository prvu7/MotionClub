package com.motionclub.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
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
    @JsonProperty("isTodayCompleted")
    private boolean isTodayCompleted;
    @JsonProperty("isRestDay")
    private boolean isRestDay;
}
