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

    @Column
    private LocalDateTime dateTime;

    @Column(length = 100)
    private String runType;

    @Column(length = 50)
    private String status;

    @Column
    private Boolean isPlanned;

    @Column(precision = 6, scale = 2)
    private BigDecimal distanceKm;

    @Column
    private Integer durationMinutes;

    @Column(precision = 5, scale = 2)
    private BigDecimal avgPaceMinPerKm;

    @Column(precision = 5, scale = 2)
    private BigDecimal bestPaceMinPerKm;

    @Column
    private Integer elevationGainM;

    @Column
    private Integer elevationLossM;

    @Column
    private Integer avgHeartRate;

    @Column
    private Integer maxHeartRate;

    @Column
    private Integer avgCadenceSpm;

    @Column
    private Integer caloriesBurned;

    private Integer rpe;

    @Column
    private String routeName;

    @Column(length = 100)
    private String weatherCondition;

    @Column(length = 100)
    private String surfaceType;

    @Column
    private String notes;

    @OneToMany(mappedBy = "runSession", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RunInterval> runIntervals = new ArrayList<>();
}
