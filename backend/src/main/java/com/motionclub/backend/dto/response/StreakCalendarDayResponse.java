package com.motionclub.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreakCalendarDayResponse {
    private LocalDate date;
    private int loggedCount;
    @JsonProperty("isPerfect")
    private boolean isPerfect;
    @JsonProperty("isRestDay")
    private boolean isRestDay;
}
