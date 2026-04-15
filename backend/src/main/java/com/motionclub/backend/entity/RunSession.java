package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "run_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RunSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "athlete_profile_id", nullable = false)
    private AthleteProfile athleteProfile;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "run_type", length = 100)
    private RunType runType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private SessionStatus status;

    @Column(name = "is_planned")
    @Builder.Default
    private Boolean isPlanned = false;

    @Column(name = "distance_m")
    private Integer distanceM;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "avg_pace_seconds_per_km")
    private Integer avgPaceSecondsPerKm;

    @Column(name = "best_pace_seconds_per_km")
    private Integer bestPaceSecondsPerKm;

    @Column(name = "elevation_gain_m")
    private Integer elevationGainM;

    @Column(name = "elevation_loss_m")
    private Integer elevationLossM;

    @Column(name = "avg_heart_rate")
    private Integer avgHeartRate;

    @Column(name = "max_heart_rate")
    private Integer maxHeartRate;

    @Column(name = "avg_cadence_spm")
    private Integer avgCadenceSpm;

    @Column(name = "calories_burned")
    private Integer caloriesBurned;

    @Column
    private Integer rpe;

    @Column(name = "route_name")
    private String routeName;

    @Enumerated(EnumType.STRING)
    @Column(name ="weather_condition", length = 50)
    private WeatherCondition weatherCondition;

    @Enumerated(EnumType.STRING)
    @Column(name = "surface_type", length = 50)
    private SurfaceType surfaceType;

    @Column
    private String notes;

    @OneToMany(mappedBy = "runSession", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RunInterval> runIntervals = new ArrayList<>();
}
