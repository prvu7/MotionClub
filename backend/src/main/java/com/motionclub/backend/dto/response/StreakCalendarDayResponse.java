package com.motionclub.backend.dto.response;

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
    private boolean isPerfect;
}
