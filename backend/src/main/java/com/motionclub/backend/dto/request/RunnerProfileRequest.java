package com.motionclub.backend.dto.request;

import com.motionclub.backend.entity.ExperienceLevel;
import com.motionclub.backend.entity.Gender;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class RunnerProfileRequest {

    private Gender gender;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Min(value = 50, message = "Height must be at least 50 cm")
    @Max(value = 250, message = "Height must be at most 250 cm")
    private Integer heightCm;

    @Min(value = 20, message = "Weight must be at least 20 kg")
    @Max(value = 200, message = "Weight must be at most 200 kg")
    private Integer weightKg;

    private ExperienceLevel experienceLevel;

    @Size(max = 500, message = "Goals must be at most 500 characters")
    private String goals;
}
