package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "coach_summaries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoachSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "runner_profile_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RunnerProfile runnerProfile;

    @Column(name = "summary_date", nullable = false)
    private LocalDate summaryDate;

    @Column(name = "highlights", nullable = false, columnDefinition = "TEXT")
    private String highlights;

    @Column(name = "watch_outs", nullable = false, columnDefinition = "TEXT")
    private String watchOuts;

    @Column(name = "suggestion", nullable = false, columnDefinition = "TEXT")
    private String suggestion;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;
}
