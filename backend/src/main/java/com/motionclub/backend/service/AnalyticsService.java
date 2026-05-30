package com.motionclub.backend.service;

import com.motionclub.backend.dto.response.CumulativeDistanceResponse;
import com.motionclub.backend.dto.response.CumulativePoint;
import com.motionclub.backend.dto.response.HeatmapCell;
import com.motionclub.backend.dto.response.HeatmapResponse;
import com.motionclub.backend.dto.response.PaceTrendPoint;
import com.motionclub.backend.dto.response.PaceTrendResponse;
import com.motionclub.backend.dto.response.PeriodVolume;
import com.motionclub.backend.dto.response.RunTypeBreakdownResponse;
import com.motionclub.backend.dto.response.RunTypeBucket;
import com.motionclub.backend.dto.response.VolumeComparisonResponse;
import com.motionclub.backend.entity.CompletedRun;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.AnalyticsRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import com.motionclub.backend.repository.projection.DailyDistanceProjection;
import com.motionclub.backend.repository.projection.RunTypeBucketProjection;
import com.motionclub.backend.repository.projection.VolumeTotalsProjection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.motionclub.backend.dto.response.AcwrMaturity;
import com.motionclub.backend.dto.response.AcwrResponse;
import com.motionclub.backend.dto.response.AcwrZone;
import com.motionclub.backend.dto.response.SleepDurationBucket;
import com.motionclub.backend.dto.response.SleepRpeBucketStat;
import com.motionclub.backend.dto.response.SleepRpeCorrelationResponse;
import com.motionclub.backend.entity.Sleep;
import com.motionclub.backend.repository.SleepRepository;
import com.motionclub.backend.dto.response.CareerMilestonesResponse;
import com.motionclub.backend.dto.response.TrainingAdherenceResponse;
import com.motionclub.backend.entity.PlannedRun;
import com.motionclub.backend.repository.PlannedRunRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final int PACE_TREND_WEEKS = 4;
    private static final int RUN_TYPE_BREAKDOWN_WEEKS = 4;
    private static final int HEATMAP_DAYS = 56;
    private static final int SLEEP_RPE_WINDOW_DAYS = 56;
    private static final int ADHERENCE_WINDOW_DAYS = 28;

    private final AnalyticsRepository analyticsRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final SleepRepository sleepRepository;
    private final PlannedRunRepository plannedRunRepository;

    @Transactional(readOnly = true)
    public VolumeComparisonResponse getVolumeComparison(Long userId, int windowDays) {
        RunnerProfile runner = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();

        LocalDate currentStartDate = today.minusDays(windowDays - 1L);
        LocalDate previousEndDate = currentStartDate.minusDays(1);
        LocalDate previousStartDate = previousEndDate.minusDays(windowDays - 1L);

        PeriodVolume current = computePeriodVolume(runner.getId(), currentStartDate, today);
        PeriodVolume previous = computePeriodVolume(runner.getId(), previousStartDate, previousEndDate);

        return VolumeComparisonResponse.builder()
                .windowDays(windowDays)
                .current(current)
                .previous(previous)
                .build();
    }

    @Transactional(readOnly = true)
    public AcwrResponse getAcwr(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();

        LocalDateTime earliest = analyticsRepository.findEarliestStartedAt(runner.getId());
        int daysOfHistory = earliest == null
                ? 0
                : (int) ChronoUnit.DAYS.between(earliest.toLocalDate(), today) + 1;

        LocalDate acuteStart = today.minusDays(6);
        LocalDate acuteEnd = today;
        LocalDate chronicStart = today.minusDays(27);
        LocalDate chronicEnd = today.minusDays(7);

        double acuteLoad = analyticsRepository.sumSessionRpeLoadInRange(
                runner.getId(),
                acuteStart.atStartOfDay(),
                acuteEnd.plusDays(1).atStartOfDay());

        double chronicLoad = analyticsRepository.sumSessionRpeLoadInRange(
                runner.getId(),
                chronicStart.atStartOfDay(),
                chronicEnd.plusDays(1).atStartOfDay());

        double avgDailyAcute = acuteLoad / 7.0;

        int effectiveChronicDays = Math.min(21, Math.max(0, daysOfHistory - 7));
        double avgDailyChronic = effectiveChronicDays > 0
                ? chronicLoad / effectiveChronicDays
                : 0.0;

        AcwrMaturity maturity = determineMaturity(daysOfHistory);

        Double acwr = null;
        AcwrZone zone = null;
        if (maturity != AcwrMaturity.WARMING_UP && avgDailyChronic > 0) {
            acwr = avgDailyAcute / avgDailyChronic;
            zone = determineZone(acwr);
        }

        return AcwrResponse.builder()
                .maturity(maturity)
                .zone(zone)
                .acwr(acwr)
                .acuteLoad(acuteLoad)
                .chronicLoad(chronicLoad)
                .avgDailyAcute(avgDailyAcute)
                .avgDailyChronic(avgDailyChronic)
                .daysOfHistory(daysOfHistory)
                .acuteWindowStart(acuteStart)
                .acuteWindowEnd(acuteEnd)
                .chronicWindowStart(chronicStart)
                .chronicWindowEnd(chronicEnd)
                .build();
    }

    @Transactional(readOnly = true)
    public CumulativeDistanceResponse getCumulativeDistance(Long userId, int windowDays) {
        RunnerProfile runner = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();

        LocalDate currentStartDate = today.minusDays(windowDays - 1L);
        LocalDate previousEndDate = currentStartDate.minusDays(1);
        LocalDate previousStartDate = previousEndDate.minusDays(windowDays - 1L);

        List<CumulativePoint> current = buildCumulativeSeries(
                runner.getId(), currentStartDate, today, windowDays);
        List<CumulativePoint> previous = buildCumulativeSeries(
                runner.getId(), previousStartDate, previousEndDate, windowDays);

        return CumulativeDistanceResponse.builder()
                .windowDays(windowDays)
                .current(current)
                .previous(previous)
                .build();
    }

    @Transactional(readOnly = true)
    public SleepRpeCorrelationResponse getSleepRpeCorrelation(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();
        LocalDate windowStart = today.minusDays(SLEEP_RPE_WINDOW_DAYS - 1L);
        LocalDate windowEnd = today;

        List<CompletedRun> runs = analyticsRepository.findRunsInRange(
                runner.getId(),
                windowStart.atStartOfDay(),
                windowEnd.plusDays(1).atStartOfDay());

        List<Sleep> sleeps = sleepRepository.findByRunnerProfileIdAndLogDateBetweenOrderByLogDateAsc(
                runner.getId(), windowStart, windowEnd);

        Map<LocalDate, Integer> sleepByDate = new HashMap<>();
        for (Sleep s : sleeps) {
            if (s.getDurationMinutes() != null) {
                sleepByDate.put(s.getLogDate(), s.getDurationMinutes());
            }
        }

        Map<SleepDurationBucket, List<Integer>> bucketRpes = new EnumMap<>(SleepDurationBucket.class);
        for (SleepDurationBucket b : SleepDurationBucket.values()) {
            bucketRpes.put(b, new ArrayList<>());
        }

        int runsExcludedNoRpe = 0;
        int runsExcludedNoSleep = 0;

        for (CompletedRun run : runs) {
            if (run.getRpe() == null) {
                runsExcludedNoRpe++;
                continue;
            }
            LocalDate runDate = run.getStartedAt().toLocalDate();
            Integer sleepDurationMinutes = sleepByDate.get(runDate);
            if (sleepDurationMinutes == null) {
                runsExcludedNoSleep++;
                continue;
            }
            SleepDurationBucket bucket = classifyBucket(sleepDurationMinutes);
            bucketRpes.get(bucket).add(run.getRpe());
        }

        List<SleepRpeBucketStat> buckets = new ArrayList<>(4);
        int totalPairedRuns = 0;
        for (SleepDurationBucket b : SleepDurationBucket.values()) {
            List<Integer> rpes = bucketRpes.get(b);
            Double avgRpe = rpes.isEmpty()
                    ? null
                    : rpes.stream().mapToInt(Integer::intValue).average().getAsDouble();
            buckets.add(SleepRpeBucketStat.builder()
                    .bucket(b)
                    .avgRpe(avgRpe)
                    .runCount(rpes.size())
                    .build());
            totalPairedRuns += rpes.size();
        }

        return SleepRpeCorrelationResponse.builder()
                .buckets(buckets)
                .totalPairedRuns(totalPairedRuns)
                .totalRunsInWindow(runs.size())
                .runsExcludedNoRpe(runsExcludedNoRpe)
                .runsExcludedNoSleep(runsExcludedNoSleep)
                .windowDays(SLEEP_RPE_WINDOW_DAYS)
                .windowStart(windowStart)
                .windowEnd(windowEnd)
                .build();
    }

    @Transactional(readOnly = true)
    public CareerMilestonesResponse getCareerMilestones(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        VolumeTotalsProjection totals = analyticsRepository.sumVolumeTotalsAllTime(runner.getId());

        return CareerMilestonesResponse.builder()
                .totalDistanceMeters(totals.getTotalDistanceMeters())
                .totalDurationSeconds(totals.getTotalDurationSeconds())
                .totalRuns(totals.getRunCount().intValue())
                .build();
    }

    @Transactional(readOnly = true)
    public PaceTrendResponse getPaceTrend(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusWeeks(PACE_TREND_WEEKS).plusDays(1);

        List<CompletedRun> runs = analyticsRepository.findRunsInRange(
                runner.getId(),
                startDate.atStartOfDay(),
                today.plusDays(1).atStartOfDay());

        List<PaceTrendPoint> points = runs.stream()
                .map(run -> PaceTrendPoint.builder()
                        .runId(run.getId())
                        .startedAt(run.getStartedAt())
                        .distanceMeters(run.getDistanceMeters())
                        .avgPaceSecondsPerKm(run.getAvgPaceSecondsPerKm())
                        .runType(run.getRunType())
                        .build())
                .toList();

        return PaceTrendResponse.builder()
                .points(points)
                .build();
    }

    @Transactional(readOnly = true)
    public RunTypeBreakdownResponse getRunTypeBreakdown(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusWeeks(RUN_TYPE_BREAKDOWN_WEEKS).plusDays(1);

        List<RunTypeBucketProjection> projections = analyticsRepository.aggregateRunTypeBucketsInRange(
                runner.getId(),
                startDate.atStartOfDay(),
                today.plusDays(1).atStartOfDay());

        List<RunTypeBucket> buckets = projections.stream()
                .map(p -> RunTypeBucket.builder()
                        .runType(p.getRunType())
                        .runCount(p.getRunCount().intValue())
                        .totalDistanceMeters(p.getTotalDistanceMeters())
                        .build())
                .toList();

        return RunTypeBreakdownResponse.builder()
                .windowDays(RUN_TYPE_BREAKDOWN_WEEKS * 7)
                .buckets(buckets)
                .build();
    }

    @Transactional(readOnly = true)
    public HeatmapResponse getHeatmap(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(HEATMAP_DAYS - 1L);

        List<DailyDistanceProjection> projections = analyticsRepository.aggregateDailyDistanceInRange(
                runner.getId(),
                startDate.atStartOfDay(),
                today.plusDays(1).atStartOfDay());

        List<HeatmapCell> cells = projections.stream()
                .map(p -> HeatmapCell.builder()
                        .date(p.getRunDate())
                        .totalDistanceMeters(p.getTotalDistanceMeters())
                        .runCount(p.getRunCount().intValue())
                        .build())
                .toList();

        return HeatmapResponse.builder()
                .startDate(startDate)
                .endDate(today)
                .cells(cells)
                .build();
    }

    @Transactional(readOnly = true)
    public TrainingAdherenceResponse getWorkoutAdherence(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        LocalDate today = LocalDate.now();
        LocalDate windowStart = today.minusDays(ADHERENCE_WINDOW_DAYS - 1L);
        LocalDate windowEnd = today.minusDays(1); // exclude today — pending plans don't count

        List<PlannedRun> plans = plannedRunRepository
                .findAllByRunnerProfileIdAndPlannedDateBetweenOrderByPlannedDateAsc(
                        runner.getId(), windowStart, windowEnd);

        List<CompletedRun> runs = analyticsRepository.findRunsInRange(
                runner.getId(),
                windowStart.atStartOfDay(),
                windowEnd.plusDays(1).atStartOfDay());

        Set<LocalDate> completedDates = runs.stream()
                .map(r -> r.getStartedAt().toLocalDate())
                .collect(Collectors.toSet());

        Set<LocalDate> plannedDates = plans.stream()
                .map(PlannedRun::getPlannedDate)
                .collect(Collectors.toSet());

        int totalPlans = plans.size();
        int completedPlans = (int) plans.stream()
                .filter(p -> completedDates.contains(p.getPlannedDate()))
                .count();
        int missedPlans = totalPlans - completedPlans;

        int bonusRuns = (int) runs.stream()
                .filter(r -> !plannedDates.contains(r.getStartedAt().toLocalDate()))
                .count();

        Double adherencePercent = totalPlans == 0
                ? null
                : (completedPlans * 100.0) / totalPlans;

        return TrainingAdherenceResponse.builder()
                .adherencePercent(adherencePercent)
                .totalPlans(totalPlans)
                .completedPlans(completedPlans)
                .missedPlans(missedPlans)
                .bonusRuns(bonusRuns)
                .windowDays(ADHERENCE_WINDOW_DAYS)
                .windowStart(windowStart)
                .windowEnd(windowEnd)
                .build();
    }

    private PeriodVolume computePeriodVolume(Long runnerProfileId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime startInclusive = startDate.atStartOfDay();
        LocalDateTime endExclusive = endDate.plusDays(1).atStartOfDay();

        VolumeTotalsProjection totals = analyticsRepository.sumVolumeTotalsInRange(
                runnerProfileId, startInclusive, endExclusive);

        return PeriodVolume.builder()
                .startDate(startDate)
                .endDate(endDate)
                .totalDistanceMeters(totals.getTotalDistanceMeters())
                .totalDurationSeconds(totals.getTotalDurationSeconds())
                .runCount(totals.getRunCount().intValue())
                .totalElevationGainMeters(totals.getTotalElevationGainMeters().intValue())
                .build();
    }

    private List<CumulativePoint> buildCumulativeSeries(
            Long runnerProfileId, LocalDate startDate, LocalDate endDate, int windowDays) {

        List<DailyDistanceProjection> dailyTotals = analyticsRepository.aggregateDailyDistanceInRange(
                runnerProfileId,
                startDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay());

        Map<LocalDate, Long> distanceByDate = new HashMap<>();
        for (DailyDistanceProjection p : dailyTotals) {
            distanceByDate.put(p.getRunDate(), p.getTotalDistanceMeters());
        }

        List<CumulativePoint> series = new ArrayList<>(windowDays);
        long runningTotal = 0L;
        for (int dayIndex = 0; dayIndex < windowDays; dayIndex++) {
            LocalDate date = startDate.plusDays(dayIndex);
            runningTotal += distanceByDate.getOrDefault(date, 0L);
            series.add(CumulativePoint.builder()
                    .dayIndex(dayIndex)
                    .cumulativeDistanceMeters(runningTotal)
                    .build());
        }
        return series;
    }

    private AcwrMaturity determineMaturity(int daysOfHistory) {
        if (daysOfHistory < 8) return AcwrMaturity.WARMING_UP;
        if (daysOfHistory < 28) return AcwrMaturity.PRELIMINARY;
        return AcwrMaturity.STABLE;
    }

    private AcwrZone determineZone(double acwr) {
        if (acwr < 0.8) return AcwrZone.UNDERTRAINING;
        if (acwr <= 1.3) return AcwrZone.OPTIMAL;
        if (acwr <= 1.5) return AcwrZone.CAUTION;
        return AcwrZone.HIGH_RISK;
    }

    private SleepDurationBucket classifyBucket(int durationMinutes) {
        if (durationMinutes < 360) return SleepDurationBucket.LESS_THAN_6H;
        if (durationMinutes < 420) return SleepDurationBucket.SIX_TO_SEVEN;
        if (durationMinutes < 480) return SleepDurationBucket.SEVEN_TO_EIGHT;
        return SleepDurationBucket.MORE_THAN_8H;
    }

    private RunnerProfile getRunnerProfile(Long userId) {
        return runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Runner profile not found for user: " + userId));
    }
}