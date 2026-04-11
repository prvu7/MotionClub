package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "body_measurements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BodyMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "athlete_profile_id", nullable = false)
    private AthleteProfile athleteProfile;

    @Column(length = 100)
    private String measurementType;

    @Column(precision = 10, scale = 2)
    private BigDecimal value;

    @Column(length = 50)
    private String unit;

    @Column
    private LocalDate measuredOn;

    @Column
    private String notes;
}
