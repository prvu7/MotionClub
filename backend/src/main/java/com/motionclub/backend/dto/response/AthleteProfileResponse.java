package com.motionclub.backend.dto.response;

import com.motionclub.backend.entity.ExperienceLevel;
import com.motionclub.backend.entity.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class AthleteProfileResponse {
    private Long id;
    private Gender gender;
    private LocalDate dateOfBirth;
    private BigDecimal heightCm;
    private BigDecimal weightKg;
    private ExperienceLevel experienceLevel;
    private String goals;
    private String avatarUrl;
}
