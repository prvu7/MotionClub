package com.motionclub.backend.service;

import com.motionclub.backend.client.GeminiClient;
import com.motionclub.backend.client.dto.CoachInputBundle;
import com.motionclub.backend.client.dto.CoachModelOutput;
import com.motionclub.backend.dto.response.CoachStatus;
import com.motionclub.backend.dto.response.CoachSummaryResponse;
import com.motionclub.backend.dto.response.MissingCoachRequirement;
import com.motionclub.backend.entity.CoachSummary;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.ConflictException;
import com.motionclub.backend.exception.IncompleteDataException;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.CoachSummaryRepository;
import com.motionclub.backend.repository.CompletedRunRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CoachSummaryService {

    private static final int PREREQUISITE_RUNS_WINDOW_DAYS = 28;

    private final CoachSummaryRepository coachSummaryRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final CompletedRunRepository completedRunRepository;
    private final CoachInputBundleBuilder bundleBuilder;
    private final GeminiClient geminiClient;

    @Transactional(readOnly = true)
    public CoachSummaryResponse getToday(Long userId) {
        RunnerProfile profile = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();

        Optional<CoachSummary> existing = coachSummaryRepository
                .findByRunnerProfileIdAndSummaryDate(profile.getId(), today);
        if (existing.isPresent()) {
            return mapToAvailable(existing.get());
        }

        List<MissingCoachRequirement> missing = checkPrerequisites(profile.getId(), today);
        if (!missing.isEmpty()) {
            return CoachSummaryResponse.builder()
                    .status(CoachStatus.UNAVAILABLE)
                    .date(today)
                    .missingRequirements(missing)
                    .build();
        }

        return CoachSummaryResponse.builder()
                .status(CoachStatus.NOT_GENERATED_YET)
                .date(today)
                .build();
    }

    @Transactional
    public CoachSummaryResponse generateToday(Long userId) {
        RunnerProfile profile = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();

        if (coachSummaryRepository.existsByRunnerProfileIdAndSummaryDate(profile.getId(), today)) {
            throw new ConflictException("Coach summary has already been generated today.");
        }

        List<MissingCoachRequirement> missing = checkPrerequisites(profile.getId(), today);
        if (!missing.isEmpty()) {
            throw new IncompleteDataException("Not enough data to generate a coach summary. Log at least one run in the last " + PREREQUISITE_RUNS_WINDOW_DAYS + " days.");
        }

        CoachInputBundle bundle = bundleBuilder.build(userId, today);
        CoachModelOutput output = geminiClient.generateCoachSummary(bundle);

        CoachSummary saved = coachSummaryRepository.save(CoachSummary.builder()
                .runnerProfile(profile)
                .summaryDate(today)
                .highlights(output.getHighlights())
                .watchOuts(output.getWatchOuts())
                .suggestion(output.getSuggestion())
                .generatedAt(LocalDateTime.now())
                .build());

        return mapToAvailable(saved);
    }

    private List<MissingCoachRequirement> checkPrerequisites(Long profileId, LocalDate today) {
        List<MissingCoachRequirement> missing = new ArrayList<>();

        LocalDateTime windowStart = today.minusDays(PREREQUISITE_RUNS_WINDOW_DAYS - 1L).atStartOfDay();
        LocalDateTime windowEnd = today.plusDays(1).atStartOfDay();

        long recentRuns = completedRunRepository.countByRunnerProfileIdAndStartedAtBetween(
                profileId, windowStart, windowEnd);
        if (recentRuns == 0) {
            missing.add(MissingCoachRequirement.NO_RUNS_IN_LAST_28_DAYS);
        }

        return missing;
    }

    private RunnerProfile getRunnerProfile(Long userId) {
        return runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner profile not found for user: " + userId));
    }

    private CoachSummaryResponse mapToAvailable(CoachSummary entity) {
        return CoachSummaryResponse.builder()
                .status(CoachStatus.AVAILABLE)
                .date(entity.getSummaryDate())
                .generatedAt(entity.getGeneratedAt())
                .highlights(entity.getHighlights())
                .watchOuts(entity.getWatchOuts())
                .suggestion(entity.getSuggestion())
                .build();
    }
}
