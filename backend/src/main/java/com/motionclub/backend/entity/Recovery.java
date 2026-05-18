package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "recoveries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recovery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "runner_profile_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RunnerProfile runnerProfile;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "soreness_level")
    private Integer sorenessLevel;

    @Column(name = "fatigue_level")
    private Integer fatigueLevel;

    @Column(name = "stress_level")
    private Integer stressLevel;

    @Column(name = "hydration_level")
    private Integer hydrationLevel;

    @Column(name = "recovery_method", length = 255)
    private String recoveryMethod;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
