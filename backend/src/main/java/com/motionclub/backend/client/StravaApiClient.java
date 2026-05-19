package com.motionclub.backend.client;

import com.motionclub.backend.client.dto.StravaActivityResponse;
import com.motionclub.backend.client.dto.StravaTokenResponse;
import com.motionclub.backend.config.StravaProperties;
import com.motionclub.backend.exception.StravaApiException;
import com.motionclub.backend.exception.StravaAuthException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class StravaApiClient {

    private final RestClient stravaOAuthRestClient;
    private final RestClient stravaApiRestClient;
    private final StravaProperties properties;

    public StravaTokenResponse exchangeCodeForToken(String authorizationCode) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());
        form.add("code", authorizationCode);
        form.add("grant_type", "authorization_code");

        try {
            StravaTokenResponse response = stravaOAuthRestClient.post()
                    .uri(properties.getTokenUrl())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        log.error("Strava token exchange returned 4xx: status={}", res.getStatusCode());
                        throw new StravaAuthException(
                                "Strava authorization code is invalid or expired");
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        log.error("Strava token exchange returned 5xx: status={}", res.getStatusCode());
                        throw new StravaApiException(
                                "Strava token service is currently unavailable");
                    })
                    .body(StravaTokenResponse.class);

            if (response == null || response.getAccessToken() == null) {
                log.error("Strava token exchange returned empty/null body");
                throw new StravaApiException("Strava returned an empty token response");
            }
            return response;
        } catch (ResourceAccessException e) {
            log.error("Strava token exchange network error", e);
            throw new StravaApiException("Strava token service is unreachable", e);
        }
    }

    public StravaTokenResponse refreshAccessToken(String refreshToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", properties.getClientId());
        form.add("client_secret", properties.getClientSecret());
        form.add("grant_type", "refresh_token");
        form.add("refresh_token", refreshToken);

        try {
            StravaTokenResponse response = stravaOAuthRestClient.post()
                    .uri(properties.getTokenUrl())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        log.error("Strava token refresh returned 4xx: status={}", res.getStatusCode());
                        // 4xx on refresh almost always means the refresh token was revoked.
                        throw new StravaAuthException(
                                "Strava refresh token is no longer valid - reauth required");
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        log.error("Strava token refresh returned 5xx: status={}", res.getStatusCode());
                        throw new StravaApiException(
                                "Strava token service is currently unavailable");
                    })
                    .body(StravaTokenResponse.class);

            if (response == null || response.getAccessToken() == null) {
                log.error("Strava token refresh returned empty/null body");
                throw new StravaApiException("Strava returned an empty refresh response");
            }
            return response;
        } catch (ResourceAccessException e) {
            log.error("Strava token refresh network error", e);
            throw new StravaApiException("Strava token service is unreachable", e);
        }
    }

    public List<StravaActivityResponse> listAthleteActivities(
            String accessToken, long afterEpochSeconds, int perPage, int page) {

        String uri = UriComponentsBuilder.fromPath("/athlete/activities")
                .queryParam("after", afterEpochSeconds)
                .queryParam("per_page", perPage)
                .queryParam("page", page)
                .toUriString();

        try {
            List<StravaActivityResponse> response = stravaApiRestClient.get()
                    .uri(uri)
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        log.error("Strava activities list returned 4xx: status={}", res.getStatusCode());
                        // 401 = expired/revoked token. 403 = scope problem. Both reauth-flavored.
                        if (res.getStatusCode().value() == 401 || res.getStatusCode().value() == 403) {
                            throw new StravaAuthException(
                                    "Strava access denied - reauth required");
                        }
                        // 429 (rate limit) or 400 (bad params) - lump into api exception.
                        throw new StravaApiException(
                                "Strava rejected the activities request: " + res.getStatusCode());
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        log.error("Strava activities list returned 5xx: status={}", res.getStatusCode());
                        throw new StravaApiException(
                                "Strava is currently unavailable");
                    })
                    .body(new ParameterizedTypeReference<List<StravaActivityResponse>>() {});

            return response == null ? List.of() : response;
        } catch (ResourceAccessException e) {
            log.error("Strava activities list network error", e);
            throw new StravaApiException("Strava is unreachable", e);
        }
    }

    public void deauthorize(String accessToken) {
        try {
            stravaOAuthRestClient.post()
                    .uri(properties.getDeauthorizeUrl())
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        log.warn("Strava deauthorize returned 4xx (ignoring): status={}", res.getStatusCode());
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        log.warn("Strava deauthorize returned 5xx (ignoring): status={}", res.getStatusCode());
                    })
                    .toBodilessEntity();
        } catch (ResourceAccessException e) {
            log.warn("Strava deauthorize network error (ignoring)", e);
        }
    }
}
