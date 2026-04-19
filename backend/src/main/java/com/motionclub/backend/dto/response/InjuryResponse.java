package com.motionclub.backend.dto.response;

import com.motionclub.backend.entity.Severity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InjuryResponse {

    private Long id;
    private String bodyPart;
    private String injuryType;
    private Severity severity;
    private LocalDate occurredOn;
    private LocalDate recoveredOn;
    private Boolean isActive;
    private String notes;
}
