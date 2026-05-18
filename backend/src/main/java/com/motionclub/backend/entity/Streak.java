package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "streaks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Streak {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "runner_profile_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RunnerProfile runnerProfile;

    @Builder.Default
    @Column(name = "current_streak")
    private int currentStreak = 0;

    @Builder.Default
    @Column(name = "longest_streak")
    private int longestStreak = 0;

    @Builder.Default
    @Column(name = "total_perfect_days")
    private int totalPerfectDays = 0;

    @Column(name = "last_perfect_date")
    private LocalDate lastPerfectDate;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
