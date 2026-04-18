package com.motionclub.backend.entity;

import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "runner_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RunnerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Gender gender;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "height_cm")
    private Integer heightCm;

    @Column(name = "weight_kg")
    private Integer weightKg;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level", length = 100)
    private ExperienceLevel experienceLevel;

    @Column
    private String goals;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @OneToMany(mappedBy = "runnerProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RunSession> runSessions = new ArrayList<>();

    @OneToMany(mappedBy = "runnerProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Sleep> sleepLogs = new ArrayList<>();
}
