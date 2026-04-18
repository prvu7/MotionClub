package com.motionclub.backend.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SleepResponse {

    private Long id;
    private LocalDate logDate;
    private LocalDateTime sleepStart;
    private LocalDateTime sleepEnd;
    private Integer durationMinutes;
    private Integer sleepQuality;
    private String notes;
}
