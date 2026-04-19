package com.motionclub.backend.dto.request;

import com.motionclub.backend.entity.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class InjuryRequest {

    @NotBlank(message = "Body part is required")
    private String bodyPart;

    @NotBlank(message = "Injury type is required")
    private String injuryType;

    @NotNull(message = "Severity is required")
    private Severity severity;

    @NotNull(message = "Date of occurrence is required")
    @PastOrPresent(message = "Injury cannot occur in the future")
    private LocalDate occurredOn;

    @PastOrPresent(message = "Recovery date cannot be in the future")
    private LocalDate recoveredOn;

    private String notes;
}
