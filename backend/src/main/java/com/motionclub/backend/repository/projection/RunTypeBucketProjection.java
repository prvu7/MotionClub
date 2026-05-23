package com.motionclub.backend.repository.projection;

import com.motionclub.backend.entity.RunType;

public interface RunTypeBucketProjection {
    RunType getRunType();
    Long getRunCount();
    Long getTotalDistanceMeters();
}
