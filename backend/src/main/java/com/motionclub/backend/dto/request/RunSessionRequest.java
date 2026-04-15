package com.motionclub.backend.dto.request;

import com.motionclub.backend.entity.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class RunSessionRequest {

    private LocalDateTime dateTime;
    private RunType runType;
    private SessionStatus status;
    private Boolean isPlanned;
    private Integer distanceM;
    private Integer durationSeconds;
    private Integer avgPaceSecondsPerKm;
    private Integer bestPaceSecondsPerKm;
    private Integer elevationGainM;
    private Integer elevationLossM;
    private Integer avgHeartRate;
    private Integer maxHeartRate;
    private Integer avgCadenceSpm;
    private Integer caloriesBurned;
    private Integer rpe;
    private String routeName;
    private WeatherCondition weatherCondition;
    private SurfaceType surfaceType;
    private String notes;

    private List<RunIntervalRequest> intervals;
}
