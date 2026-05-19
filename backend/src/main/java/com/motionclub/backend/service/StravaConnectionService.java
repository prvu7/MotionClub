package com.motionclub.backend.service;

import com.motionclub.backend.dto.response.StravaConnectionStatusResponse;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.entity.StravaConnection;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.RunnerProfileRepository;
import com.motionclub.backend.repository.StravaConnectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StravaConnectionService {

    private final StravaConnectionRepository stravaConnectionRepository;
    private final RunnerProfileRepository runnerProfileRepository;

    @Transactional(readOnly = true)
    public StravaConnectionStatusResponse getStatus(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);

        Optional<StravaConnection> maybeConnection = stravaConnectionRepository
                .findByRunnerProfileId(runner.getId());

        if (maybeConnection.isEmpty()) {
            return StravaConnectionStatusResponse.builder()
                    .connected(false)
                    .needsReAuth(false)
                    .build();
        }

        StravaConnection connection = maybeConnection.get();
        return StravaConnectionStatusResponse.builder()
                .connected(true)
                .needsReAuth(Boolean.TRUE.equals(connection.getNeedsReAuth()))
                .stravaAthleteName(connection.getStravaAthleteName())
                .connectedAt(connection.getConnectedAt())
                .lastSyncAt(connection.getLastSyncAt())
                .build();
    }

    private RunnerProfile getRunnerProfile(Long userId) {
        return runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Runner profile not found for user: " + userId));
    }
}
