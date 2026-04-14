package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "athlete_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AthleteProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Gender gender;

    @Column
    private LocalDate dateOfBirth;

    @Column(precision = 5, scale = 2)
    private BigDecimal heightCm;

    @Column(precision = 5, scale = 2)
    private BigDecimal weightKg;

    @Enumerated(EnumType.STRING)
    @Column(length = 100)
    private ExperienceLevel experienceLevel;

    @Column
    private String goals;

    @Column
    private String avatarUrl;

    @OneToMany(mappedBy = "athleteProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<BodyMeasurement> bodyMeasurements = new ArrayList<>();

    @OneToMany(mappedBy = "athleteProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RunSession> runSessions = new ArrayList<>();
}
