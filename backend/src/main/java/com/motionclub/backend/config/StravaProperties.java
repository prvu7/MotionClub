package com.motionclub.backend.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "motionclub.app.strava")
@Getter
@Setter
public class StravaProperties {
    private String clientId;
    private String clientSecret;
    private String redirectUri;
    private String authorizeUrl;
    private String tokenUrl;
    private String deauthorizeUrl;
    private String apiBaseUrl;
    private String scope;
}
