package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
public class SleepRpeCorrelationResponse {
    private SleepRpeMaturity maturity;
    private List<SleepRpeBucketStat> buckets;
    private int totalPairedRuns;
    private int totalRunsInWindow;
    private int runsExcludedNoRpe;
    private int runsExcludedNoSleep;
    private int windowDays;
    private LocalDate windowStart;
    private LocalDate windowEnd;
}
