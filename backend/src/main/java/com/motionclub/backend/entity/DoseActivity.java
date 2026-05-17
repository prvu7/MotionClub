package com.motionclub.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dose_activities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoseActivity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "hormone_type", nullable = false)
    private HormoneType hormoneType;

    @Column(name = "activity_name", nullable = false)
    private String activityName;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String category;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;
}
