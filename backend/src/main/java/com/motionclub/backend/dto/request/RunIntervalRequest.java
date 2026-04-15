package com.motionclub.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RunIntervalRequest {

    private Integer repeatNumber;
    private Integer distanceM;
    private Integer durationSeconds;
    private Integer paceSecondsPerKm;
    private Integer avgHeartRate;
    private Integer restSeconds;
    private String notes;
}
