package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class StravaSyncPreviewResponse {
    private List<StravaActivityPreview> activities;
    private int lookBackDays;
}
