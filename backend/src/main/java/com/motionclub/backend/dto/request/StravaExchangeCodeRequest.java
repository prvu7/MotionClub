package com.motionclub.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StravaExchangeCodeRequest {

    @NotBlank(message = "Authorization code is required")
    private String code;
}
