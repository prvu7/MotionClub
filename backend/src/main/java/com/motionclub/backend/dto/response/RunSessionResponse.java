package com.motionclub.backend.dto.response;

import com.motionclub.backend.dto.request.RunIntervalRequest;
import com.motionclub.backend.entity.RunType;
import com.motionclub.backend.entity.SessionStatus;
import com.motionclub.backend.entity.SurfaceType;
import com.motionclub.backend.entity.WeatherCondition;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RunSessionResponse {

    private Long id;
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

    private List<RunIntervalResponse> intervals;
}
