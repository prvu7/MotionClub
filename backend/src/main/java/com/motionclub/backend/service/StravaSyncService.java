package com.motionclub.backend.service;

import com.motionclub.backend.client.StravaApiClient;
import com.motionclub.backend.client.dto.StravaActivityResponse;
import com.motionclub.backend.dto.response.StravaActivityPreview;
import com.motionclub.backend.dto.response.StravaSyncImportResponse;
import com.motionclub.backend.dto.response.StravaSyncPreviewResponse;
import com.motionclub.backend.entity.ActivityType;
import com.motionclub.backend.entity.CompletedRun;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.entity.StravaConnection;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.CompletedRunRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import com.motionclub.backend.repository.StravaConnectionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class StravaSyncService {

    public static final int LOOKBACK_DAYS = 30;
    private static final int PER_PAGE = 100;
    private static final int MAX_PAGES = 5;
    private static final Set<String> ALLOWED_SPORT_TYPES = Set.of("Run", "TrailRun", "VirtualRun");
    private final StravaApiClient stravaApiClient;
    private final StravaOAuthService stravaOAuthService;
    private final StravaConnectionRepository stravaConnectionRepository;
    private final CompletedRunRepository completedRunRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final StreakService streakService;

    @Transactional
    public StravaSyncPreviewResponse preview(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        StravaConnection connection = requireConnection(runner.getId());

        String accessToken = stravaOAuthService.ensureFreshAccessToken(connection);
        long afterEpoch = afterEpochFor(LOOKBACK_DAYS);

        List<StravaActivityResponse> allActivities = fetchAllPagesFiltered(accessToken, afterEpoch);

        Set<Long> stravaIds = allActivities.stream()
                .map(StravaActivityResponse::getId)
                .collect(Collectors.toSet());

        Set<Long> alreadyImported = stravaIds.isEmpty()
                ? Set.of()
                : new HashSet<>(completedRunRepository.findExistingStravaActivityIds(
                runner.getId(), stravaIds));

        List<StravaActivityPreview> previews = allActivities.stream()
                .map(a -> toPreview(a, alreadyImported.contains(a.getId())))
                .toList();

        return StravaSyncPreviewResponse.builder()
                .activities(previews)
                .lookBackDays(LOOKBACK_DAYS)
                .build();
    }

    @Transactional
    public StravaSyncImportResponse importSelected(Long userId, List<Long> stravaActivityIds) {
        RunnerProfile runner = getRunnerProfile(userId);
        StravaConnection connection = requireConnection(runner.getId());
        String accessToken = stravaOAuthService.ensureFreshAccessToken(connection);

        long afterEpoch = afterEpochFor(LOOKBACK_DAYS);
        List<StravaActivityResponse> fetched = fetchAllPagesFiltered(accessToken, afterEpoch);
        Map<Long, StravaActivityResponse> fetchedById = fetched.stream()
                .collect(Collectors.toMap(StravaActivityResponse::getId, a -> a, (a, b) -> a));

        Set<Long> selected = new HashSet<>(stravaActivityIds);

        Set<Long> alreadyImported = selected.isEmpty()
                ? Set.of()
                : new HashSet<>(completedRunRepository.findExistingStravaActivityIds(
                runner.getId(), selected));

        List<CompletedRun> toSave = new ArrayList<>();
        int skipped = 0;
        for (Long stravaId : selected) {
            StravaActivityResponse activity = fetchedById.get(stravaId);
            if (activity == null) {
                log.info("Skipping import of strava activity {} for runner {}: not in fetched window",
                        stravaId, runner.getId());
                skipped++;
                continue;
            }
            if (alreadyImported.contains(stravaId)) {
                skipped++;
                continue;
            }
            toSave.add(buildCompletedRun(runner, activity));
        }

        List<CompletedRun> saved = completedRunRepository.saveAll(toSave);

        for (CompletedRun run : saved) {
            streakService.logActivity(
                    runner.getId(),
                    run.getStartedAt().toLocalDate(),
                    ActivityType.TRAINING);
        }

        connection.setLastSyncAt(LocalDateTime.now(ZoneOffset.UTC));
        stravaConnectionRepository.save(connection);

        return StravaSyncImportResponse.builder()
                .importedCount(saved.size())
                .skippedCount(skipped)
                .importedCompletedRunIds(saved.stream().map(CompletedRun::getId).toList())
                .build();
    }

    private List<StravaActivityResponse> fetchAllPagesFiltered(String accessToken, long afterEpoch) {
        List<StravaActivityResponse> out = new ArrayList<>();
        for (int page = 1; page <= MAX_PAGES; page++) {
            List<StravaActivityResponse> batch = stravaApiClient
                    .listAthleteActivities(accessToken, afterEpoch, PER_PAGE, page);
            if (batch.isEmpty()) break;
            for (StravaActivityResponse activity : batch) {
                if (ALLOWED_SPORT_TYPES.contains(activity.getSportType())) {
                    out.add(activity);
                }
            }
            if (batch.size() < PER_PAGE) break;
        }
        return out;
    }

    private StravaActivityPreview toPreview(StravaActivityResponse activity, boolean alreadyImported) {
        return StravaActivityPreview.builder()
                .stravaActivityId(activity.getId())
                .name(activity.getName())
                .sportType(activity.getSportType())
                .startedAt(toUtcLocalDateTime(activity.getStartDate()))
                .distanceMeters(roundOrZero(activity.getDistance()))
                .durationSeconds(activity.getMovingTime() == null ? 0 : activity.getMovingTime())
                .alreadyImported(alreadyImported)
                .build();
    }

    private CompletedRun buildCompletedRun(RunnerProfile runner, StravaActivityResponse activity) {
        String polyline = activity.getMap() == null ? null : activity.getMap().getSummaryPolyline();
        return CompletedRun.builder()
                .runnerProfile(runner)
                .stravaActivityId(activity.getId())
                .name(activity.getName())
                .startedAt(toUtcLocalDateTime(activity.getStartDate()))
                .distanceMeters(roundOrZero(activity.getDistance()))
                .durationSeconds(activity.getMovingTime() == null ? 0 : activity.getMovingTime())
                .avgPaceSecondsPerKm(computePaceOrZero(activity.getAverageSpeed()))
                .maxPaceSecondsPerKm(computePaceSecondsPerKm(activity.getMaxSpeed()))
                .elevationGainMeters(roundOrNull(activity.getTotalElevationGain()))
                .elevHighMeters(roundOrNull(activity.getElevHigh()))
                .elevLowMeters(roundOrNull(activity.getElevLow()))
                .avgHr(roundOrNull(activity.getAverageHeartRate()))
                .maxHr(roundOrNull(activity.getMaxHeartRate()))
                .mapPolyline(polyline == null || polyline.isBlank() ? null : polyline)
                .manual(Boolean.TRUE.equals(activity.getManual()))
                // runType, rpe, notes left null - user fills in post-import.
                .build();
    }

    private long afterEpochFor(int lookBackDays) {
        return Instant.now().minus(lookBackDays, ChronoUnit.DAYS).getEpochSecond();
    }

    private LocalDateTime toUtcLocalDateTime(Instant instant) {
        if (instant == null) {
            return LocalDateTime.now(ZoneOffset.UTC);
        }
        return instant.atZone(ZoneOffset.UTC).toLocalDateTime();
    }

    private Integer computePaceSecondsPerKm(Double speedMps) {
        if (speedMps == null || speedMps <= 0.0) return null;
        return (int) Math.round(1000.0 / speedMps);
    }

    private int computePaceOrZero(Double speedMps) {
        Integer pace = computePaceSecondsPerKm(speedMps);
        return pace == null ? 0 : pace;
    }

    private Integer roundOrNull(Double value) {
        return value == null ? null : (int) Math.round(value);
    }

    private int roundOrZero(Double value) {
        return value == null ? 0 : (int) Math.round(value);
    }

    private RunnerProfile getRunnerProfile(Long userId) {
        return runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner profile not found for user: " + userId));
    }

    private StravaConnection requireConnection(Long runnerProfileId) {
        return stravaConnectionRepository
                .findByRunnerProfileId(runnerProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("No Strava connection - connect Strava first"));
    }
}
