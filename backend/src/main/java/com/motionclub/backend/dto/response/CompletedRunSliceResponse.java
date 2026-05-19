package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class CompletedRunSliceResponse {
    private List<CompletedRunResponse> items;
    private boolean hasMore;
}
