package com.motionclub.backend.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StravaAuthorizeUrlResponse {
    private String authorizeUrl;
}
