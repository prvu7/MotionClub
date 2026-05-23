package com.motionclub.backend.repository.projection;

import java.time.LocalDate;

public interface DailyDistanceProjection {
    LocalDate getRunDate();
    Long getTotalDistanceMeters();
    Long getRunCount();
}
