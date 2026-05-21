package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "completed_runs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompletedRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "runner_profile_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RunnerProfile runnerProfile;

    @Column(name = "strava_activity_id", nullable = false)
    private Long stravaActivityId;

    @Column(nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "run_type", length = 20)
    private RunType runType;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "distance_meters", nullable = false)
    private Integer distanceMeters;

    @Column(name = "duration_seconds", nullable = false)
    private Integer durationSeconds;

    @Column(name = "avg_pace_seconds_per_km", nullable = false)
    private Integer avgPaceSecondsPerKm;

    @Column(name = "max_pace_seconds_per_km", nullable = false)
    private Integer maxPaceSecondsPerKm;

    @Column(name = "elev_high_meters")
    private Integer elevHighMeters;

    @Column(name = "elev_low_meters")
    private Integer elevLowMeters;

    @Column(name = "elevation_gain_meters")
    private Integer elevationGainMeters;

    @Column(name = "avg_hr")
    private Integer avgHr;

    @Column(name = "max_hr")
    private Integer maxHr;

    @Column(name = "map_polyline", columnDefinition = "TEXT")
    private String mapPolyline;

    @Column(nullable = false)
    @Builder.Default
    private Boolean manual = false;

    private Integer rpe;

    @Column(length = 500)
    private String notes;

    @CreationTimestamp
    @Column(name = "imported_at", updatable = false)
    private LocalDateTime importedAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
