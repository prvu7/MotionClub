package com.motionclub.backend.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "motionclub.app.gemini")
@Getter
@Setter
public class GeminiProperties {
    private String key;
    private String url;
    private String model;
}
