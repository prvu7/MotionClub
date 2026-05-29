package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SleepRpeBucketStat {
    private SleepDurationBucket bucket;
    private Double avgRpe;
    private int runCount;
}
