package com.motionclub.backend.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class StravaSyncImportRequest {

    @NotNull(message = "stravaActivityIds is required")
    @NotEmpty(message = "Select at least one activity to import")
    private List<Long> stravaActivityIds;
}
