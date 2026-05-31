package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "streak_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StreakLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "runner_profile_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RunnerProfile runnerProfile;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(name = "training_logged")
    @Builder.Default
    private boolean trainingLogged = false;

    @Column(name = "nutrition_logged")
    @Builder.Default
    private boolean nutritionLogged = false;

    @Column(name = "sleep_logged")
    @Builder.Default
    private boolean sleepLogged = false;

    @Column(name = "dose_logged")
    @Builder.Default
    private boolean doseLogged = false;

    @Column(name = "is_completed")
    @Builder.Default
    private boolean isCompleted = false;

    @Column(name = "rest_day")
    @Builder.Default
    private boolean restDay = false;

    public boolean isPerfectDay() {
        return (trainingLogged || restDay) && nutritionLogged && sleepLogged && doseLogged;
    }
}
