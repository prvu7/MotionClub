package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "nutrition_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NutritionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "runner_profile_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RunnerProfile runnerProfile;

    @Column(name = "calories_target", nullable = false)
    private Integer caloriesTarget;

    @Column(name = "protein_target_g", nullable = false)
    private Double proteinTargetG;

    @Column(name = "carbs_target_g", nullable = false)
    private Double carbsTargetG;

    @Column(name = "fat_target_g", nullable = false)
    private Double fatTargetG;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
