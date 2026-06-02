package com.motionclub.backend.service;

import com.motionclub.backend.client.dto.CoachInputBundle;
import com.motionclub.backend.dto.response.AcwrResponse;
import com.motionclub.backend.dto.response.CareerMilestonesResponse;
import com.motionclub.backend.dto.response.PaceTrendPoint;
import com.motionclub.backend.dto.response.PaceTrendResponse;
import com.motionclub.backend.dto.response.PeriodVolume;
import com.motionclub.backend.dto.response.RunTypeBreakdownResponse;
import com.motionclub.backend.dto.response.SleepRpeBucketStat;
import com.motionclub.backend.dto.response.SleepRpeCorrelationResponse;
import com.motionclub.backend.dto.response.TrainingAdherenceResponse;
import com.motionclub.backend.dto.response.VolumeComparisonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

@Service
@RequiredArgsConstructor
public class CoachInputBundleBuilder {

    private static final int VOLUME_WINDOW_DAYS = 7;
    private static final int PACE_TREND_WINDOW_WEEKS = 4;
    private static final double PACE_TREND_DELTA_THRESHOLD_SEC_PER_KM = 5.0;

    private final AnalyticsService analyticsService;

    public CoachInputBundle build(Long userId, LocalDate windowEndDate) {
        VolumeComparisonResponse volume = analyticsService.getVolumeComparison(userId, VOLUME_WINDOW_DAYS);
        AcwrResponse acwr = analyticsService.getAcwr(userId);
        PaceTrendResponse paceTrend = analyticsService.getPaceTrend(userId);
        RunTypeBreakdownResponse runTypes = analyticsService.getRunTypeBreakdown(userId);
        SleepRpeCorrelationResponse sleepRpe = analyticsService.getSleepRpeCorrelation(userId);
        TrainingAdherenceResponse adherence = analyticsService.getWorkoutAdherence(userId);
        CareerMilestonesResponse career = analyticsService.getCareerMilestones(userId);

        return CoachInputBundle.builder()
                .windowEndDate(windowEndDate)
                .volume(toVolumeSection(volume))
                .acwr(toAcwrSection(acwr))
                .pace(toPaceSection(paceTrend))
                .runType(toRunTypeSection(runTypes))
                .sleepEffort(toSleepEffortSection(sleepRpe))
                .adherence(toAdherenceSection(adherence))
                .career(toCareerSection(career))
                .build();
    }

    private CoachInputBundle.VolumeSection toVolumeSection(VolumeComparisonResponse volume) {
        return CoachInputBundle.VolumeSection.builder()
                .current(toVolumePeriod(volume.getCurrent(), volume.getWindowDays()))
                .previous(toVolumePeriod(volume.getPrevious(), volume.getWindowDays()))
                .build();
    }

    private CoachInputBundle.VolumePeriod toVolumePeriod(PeriodVolume v, int windowDays) {
        return CoachInputBundle.VolumePeriod.builder()
                .windowDays(windowDays)
                .distanceKm(round1(v.getTotalDistanceMeters() / 1000.0))
                .durationMinutes((int) Math.round(v.getTotalDurationSeconds() / 60.0))
                .runs(v.getRunCount())
                .elevationMeters(v.getTotalElevationGainMeters())
                .build();
    }

    private CoachInputBundle.AcwrSection toAcwrSection(AcwrResponse a) {
        return CoachInputBundle.AcwrSection.builder()
                .maturity(a.getMaturity().name())
                .zone(a.getZone() == null ? null : a.getZone().name())
                .ratio(a.getAcwr() == null ? null : round2(a.getAcwr()))
                .avgDailyAcuteLoad(round1(a.getAvgDailyAcute()))
                .avgDailyChronicLoad(round1(a.getAvgDailyChronic()))
                .daysOfHistory(a.getDaysOfHistory())
                .build();
    }

    private CoachInputBundle.PaceSection toPaceSection(PaceTrendResponse paceTrend) {
        List<PaceTrendPoint> points = paceTrend.getPoints();
        return CoachInputBundle.PaceSection.builder()
                .windowWeeks(PACE_TREND_WINDOW_WEEKS)
                .avgPaceSecondsPerKm(computeAvgPace(points))
                .trendDirection(derivePaceTrendDirection(points))
                .build();
    }

    private Integer computeAvgPace(List<PaceTrendPoint> points) {
        if (points == null || points.isEmpty()) return null;
        OptionalDouble avg = points.stream()
                .map(PaceTrendPoint::getAvgPaceSecondsPerKm)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average();
        return avg.isPresent() ? (int) Math.round(avg.getAsDouble()) : null;
    }

    private String derivePaceTrendDirection(List<PaceTrendPoint> points) {
        if (points == null || points.size() < 3) return "INSUFFICIENT_DATA";

        int half = points.size() / 2;
        OptionalDouble firstAvg = avgPace(points.subList(0, half));
        OptionalDouble secondAvg = avgPace(points.subList(half, points.size()));

        if (firstAvg.isEmpty() || secondAvg.isEmpty()) return "INSUFFICIENT_DATA";

        double delta = secondAvg.getAsDouble() - firstAvg.getAsDouble();
        if (delta < -PACE_TREND_DELTA_THRESHOLD_SEC_PER_KM) return "IMPROVING";
        if (delta > PACE_TREND_DELTA_THRESHOLD_SEC_PER_KM) return "REGRESSING";
        return "STABLE";
    }

    private OptionalDouble avgPace(List<PaceTrendPoint> slice) {
        return slice.stream()
                .map(PaceTrendPoint::getAvgPaceSecondsPerKm)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .average();
    }

    private CoachInputBundle.RunTypeSection toRunTypeSection(RunTypeBreakdownResponse r) {
        List<CoachInputBundle.RunTypeBucket> buckets = r.getBuckets() == null
                ? List.of()
                : r.getBuckets().stream()
                .map(b -> CoachInputBundle.RunTypeBucket.builder()
                        .runType(b.getRunType().name())
                        .runCount(b.getRunCount())
                        .distanceKm(round1(b.getTotalDistanceMeters() / 1000.0))
                        .build())
                .toList();
        return CoachInputBundle.RunTypeSection.builder()
                .windowDays(r.getWindowDays())
                .buckets(buckets)
                .build();
    }

    private CoachInputBundle.SleepEffortSection toSleepEffortSection(SleepRpeCorrelationResponse s) {
        List<CoachInputBundle.SleepEffortBucket> buckets = s.getBuckets() == null
                ? List.of()
                : s.getBuckets().stream()
                .map(this::toSleepEffortBucket)
                .toList();
        return CoachInputBundle.SleepEffortSection.builder()
                .windowDays(s.getWindowDays())
                .buckets(buckets)
                .totalPairedRuns(s.getTotalPairedRuns())
                .build();
    }

    private CoachInputBundle.SleepEffortBucket toSleepEffortBucket(SleepRpeBucketStat b) {
        return CoachInputBundle.SleepEffortBucket.builder()
                .bucket(b.getBucket().name())
                .avgRpe(b.getAvgRpe() == null ? null : round1(b.getAvgRpe()))
                .runCount(b.getRunCount())
                .build();
    }

    private CoachInputBundle.AdherenceSection toAdherenceSection(TrainingAdherenceResponse a) {
        Integer pct = a.getAdherencePercent() == null
                ? null
                : (int) Math.round(a.getAdherencePercent());
        return CoachInputBundle.AdherenceSection.builder()
                .windowDays(a.getWindowDays())
                .plannedCount(a.getTotalPlans())
                .completedCount(a.getCompletedPlans())
                .adherencePct(pct)
                .build();
    }

    private CoachInputBundle.CareerSection toCareerSection(CareerMilestonesResponse c) {
        return CoachInputBundle.CareerSection.builder()
                .totalDistanceKm(round1(c.getTotalDistanceMeters() / 1000.0))
                .totalDurationMinutes((int) Math.round(c.getTotalDurationSeconds() / 60.0))
                .totalRuns(c.getTotalRuns())
                .build();
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
