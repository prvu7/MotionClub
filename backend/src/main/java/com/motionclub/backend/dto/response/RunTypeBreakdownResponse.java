package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class RunTypeBreakdownResponse {
    private int windowDays;
    private List<RunTypeBucket> buckets;
}
