package com.motionclub.backend.service;

import com.motionclub.backend.client.StravaApiClient;
import com.motionclub.backend.client.dto.StravaTokenResponse;
import com.motionclub.backend.config.StravaProperties;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.entity.StravaConnection;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.exception.StravaAuthException;
import com.motionclub.backend.repository.StravaConnectionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
@Slf4j
public class StravaOAuthService {

    private static final long REFRESH_THRESHOLD_SECONDS = 300;

    private final StravaApiClient stravaApiClient;
    private final StravaProperties properties;
    private final StravaConnectionRepository stravaConnectionRepository;

    public String buildAuthorizeUrl() {
        return UriComponentsBuilder.fromUriString(properties.getAuthorizeUrl())
                .queryParam("client_id", properties.getClientId())
                .queryParam("response_type", "code")
                .queryParam("redirect_uri", properties.getRedirectUri())
                .queryParam("approval_prompt", "auto")
                .queryParam("scope", properties.getScope())
                .build()
                .toUriString();
    }

    @Transactional
    public StravaConnection exchangeCodeAndPersist(RunnerProfile runnerProfile, String code) {
        StravaTokenResponse tokenResponse = stravaApiClient.exchangeCodeForToken(code);

        StravaConnection connection = stravaConnectionRepository
                .findByRunnerProfileId(runnerProfile.getId())
                .orElseGet(StravaConnection::new);

        connection.setRunnerProfile(runnerProfile);
        connection.setAccessToken(tokenResponse.getAccessToken());
        connection.setRefreshToken(tokenResponse.getRefreshToken());
        connection.setTokenExpiresAt(epochToLocalDateTimeUtc(tokenResponse.getExpiresAt()));
        connection.setNeedsReAuth(false);

        // Scope is returned to the frontend via the redirect URL query params,
        // not in the token response body - so we just store what we asked for.
        if (connection.getScope() == null) {
            connection.setScope(properties.getScope());
        }

        if (tokenResponse.getAthlete() != null) {
            StravaTokenResponse.StravaAthleteSummary athlete = tokenResponse.getAthlete();
            connection.setStravaAthleteId(athlete.getId());
            connection.setStravaAthleteName(buildDisplayName(athlete));
        } else if (connection.getStravaAthleteId() == null) {
            // Defensive: an exchange response should always carry athlete data.
            log.error("Strava token exchange returned no athlete payload");
            throw new StravaAuthException("Strava did not return athlete data on exchange");
        }

        return stravaConnectionRepository.save(connection);
    }

    @Transactional
    public String ensureFreshAccessToken(StravaConnection connection) {
        if (Boolean.TRUE.equals(connection.getNeedsReAuth())) {
            throw new StravaAuthException("Strava connection needs reauth");
        }

        LocalDateTime nowUtc = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime refreshAt = connection.getTokenExpiresAt().minusSeconds(REFRESH_THRESHOLD_SECONDS);
        if (nowUtc.isBefore(refreshAt)) {
            return connection.getAccessToken();
        }

        try {
            StravaTokenResponse refreshed = stravaApiClient.refreshAccessToken(connection.getRefreshToken());
            connection.setAccessToken(refreshed.getAccessToken());
            // Strava may return a new refresh token; always persist whatever we got back.
            if (refreshed.getRefreshToken() != null) {
                connection.setRefreshToken(refreshed.getRefreshToken());
            }
            connection.setTokenExpiresAt(epochToLocalDateTimeUtc(refreshed.getExpiresAt()));
            stravaConnectionRepository.save(connection);
            return connection.getAccessToken();
        } catch (StravaAuthException e) {
            log.warn("Strava refresh failed for runner {} - marking needs_reauth",
                    connection.getRunnerProfile().getId());
            connection.setNeedsReAuth(true);
            stravaConnectionRepository.save(connection);
            throw e;
        }
    }

    @Transactional
    public void revoke(Long runnerProfileId) {
        StravaConnection connection = stravaConnectionRepository
                .findByRunnerProfileId(runnerProfileId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No Strava connection found for runner: " + runnerProfileId));
        try {
            stravaApiClient.deauthorize(connection.getAccessToken());
        } catch (RuntimeException e) {
            log.warn("Deauthorize call failed for runner {} (continuing with local delete)",
                    runnerProfileId, e);
        }
        stravaConnectionRepository.delete(connection);
    }

    private LocalDateTime epochToLocalDateTimeUtc(Long epochSeconds) {
        if (epochSeconds == null) {
            throw new StravaAuthException("Strava token response missing expiry");
        }
        return Instant.ofEpochSecond(epochSeconds).atZone(ZoneOffset.UTC).toLocalDateTime();
    }

    private String buildDisplayName(StravaTokenResponse.StravaAthleteSummary athlete) {
        String first = athlete.getFirstname() == null ? "" : athlete.getFirstname().trim();
        String last = athlete.getLastname() == null ? "" : athlete.getLastname().trim();
        String combined = (first + " " + last).trim();
        if (!combined.isEmpty()) {
            return combined;
        }
        return athlete.getUsername() != null ? athlete.getUsername() : "Strava athlete";
    }
}
