package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class AcwrResponse {

    private AcwrMaturity maturity;
    private AcwrZone zone;
    private Double acwr;
    private double acuteLoad;
    private double chronicLoad;
    private double avgDailyAcute;
    private double avgDailyChronic;
    private int daysOfHistory;
    private LocalDate acuteWindowStart;
    private LocalDate acuteWindowEnd;
    private LocalDate chronicWindowStart;
    private LocalDate chronicWindowEnd;
}
