package com.motionclub.backend.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoachInputBundle {

    private LocalDate windowEndDate;
    private VolumeSection volume;
    private AcwrSection acwr;
    private PaceSection pace;
    private RunTypeSection runType;
    private SleepEffortSection sleepEffort;
    private AdherenceSection adherence;
    private CareerSection career;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VolumeSection {
        private VolumePeriod current;
        private VolumePeriod previous;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VolumePeriod {
        private int windowDays;
        private Double distanceKm;
        private Integer durationMinutes;
        private Integer runs;
        private Integer elevationMeters;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AcwrSection {
        private String maturity;
        private String zone;
        private Double ratio;
        private Double avgDailyAcuteLoad;
        private Double avgDailyChronicLoad;
        private int daysOfHistory;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaceSection {
        private int windowWeeks;
        private Integer avgPaceSecondsPerKm;
        private String trendDirection;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RunTypeSection {
        private int windowDays;
        private List<RunTypeBucket> buckets;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RunTypeBucket {
        private String runType;
        private int runCount;
        private Double distanceKm;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SleepEffortSection {
        private int windowDays;
        private List<SleepEffortBucket> buckets;
        private int totalPairedRuns;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SleepEffortBucket {
        private String bucket;
        private Double avgRpe;
        private int runCount;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdherenceSection {
        private int windowDays;
        private int plannedCount;
        private int completedCount;
        private Integer adherencePct;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CareerSection {
        private Double totalDistanceKm;
        private Integer totalDurationMinutes;
        private int totalRuns;
    }
}