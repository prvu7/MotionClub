package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class StravaConnectionStatusResponse {
    private boolean connected;
    private boolean needsReAuth;
    private String stravaAthleteName;
    private LocalDateTime connectedAt;
    private LocalDateTime lastSyncAt;
}
