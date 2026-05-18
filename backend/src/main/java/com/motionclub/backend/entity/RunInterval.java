package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "run_intervals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RunInterval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "run_session_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private RunSession runSession;

    @Column(name = "repeat_number")
    private Integer repeatNumber;

    @Column(name = "distance_m")
    private Integer distanceM;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "pace_per_km")
    private Integer paceSecondsPerKm;

    @Column(name = "avg_heart_rate")
    private Integer avgHeartRate;

    @Column(name = "rest_seconds")
    private Integer restSeconds;

    @Column
    private String notes;
}
