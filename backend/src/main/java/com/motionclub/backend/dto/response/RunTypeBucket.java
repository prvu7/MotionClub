package com.motionclub.backend.dto.response;

import com.motionclub.backend.entity.RunType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RunTypeBucket {
    private RunType runType;
    private int runCount;
    private long totalDistanceMeters;
}
