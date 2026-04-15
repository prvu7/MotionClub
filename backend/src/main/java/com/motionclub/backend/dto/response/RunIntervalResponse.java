package com.motionclub.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RunIntervalResponse {

    private Long id;
    private Integer repeatNumber;
    private Integer distanceM;
    private Integer durationSeconds;
    private Integer paceSecondsPerKm;
    private Integer avgHeartRate;
    private Integer restSeconds;
    private String notes;
}
