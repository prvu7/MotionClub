package com.motionclub.backend.dto.request;

import com.motionclub.backend.entity.RunType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompletedRunUpdateRequest {

    private RunType runType;

    @Min(value = 1, message = "RPE must be between 1 and 10")
    @Max(value = 10, message = "RPE must be between 1 and 10")
    private Integer rpe;

    @Size(max = 500, message = "Notes must be at most 500 characters")
    private String notes;
}
