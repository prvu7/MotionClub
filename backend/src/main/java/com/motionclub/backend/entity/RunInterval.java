package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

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
    private RunSession runSession;

    @Column
    private Integer repeatNumber;

    @Column(precision = 8, scale = 2)
    private BigDecimal distanceM;

    @Column
    private Integer durationSeconds;

    @Column(precision = 5, scale = 2)
    private BigDecimal paceMinPerKm;

    @Column
    private Integer avgHeartRate;

    @Column
    private Integer restSeconds;

    @Column
    private String notes;
}
