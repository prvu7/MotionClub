package com.motionclub.backend.repository.projection;

public interface VolumeTotalsProjection {
    Long getTotalDistanceMeters();
    Long getTotalDurationSeconds();
    Long getRunCount();
    Long getTotalElevationGainMeters();
}
