package com.motionclub.backend.dto.request;

import lombok.Getter;
import lombok.Setter;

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
