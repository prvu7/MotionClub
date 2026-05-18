package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "readiness_scores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReadinessScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "runner_profile_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RunnerProfile runnerProfile;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "effort_score")
    private Integer effortScore;

    @Column(name = "nutrition_score")
    private Integer nutritionScore;

    @Column(name = "recovery_score")
    private Integer recoveryScore;

    @Column(name = "total_score", nullable = false)
    private Integer totalScore;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
