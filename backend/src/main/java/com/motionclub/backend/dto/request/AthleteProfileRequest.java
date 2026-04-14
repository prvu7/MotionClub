package com.motionclub.backend.dto.request;

import com.motionclub.backend.entity.ExperienceLevel;
import com.motionclub.backend.entity.Gender;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class AthleteProfileRequest {

    private Gender gender;
    private LocalDate dateOfBirth;
    private BigDecimal heightCm;
    private BigDecimal weightKg;
    private ExperienceLevel experienceLevel;
    private String goals;
    private String avatarUrl;
}
