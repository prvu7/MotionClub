package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class StravaSyncImportResponse {
    private int importedCount;
    private int skippedCount;
    private List<Long> importedCompletedRunIds;
}
