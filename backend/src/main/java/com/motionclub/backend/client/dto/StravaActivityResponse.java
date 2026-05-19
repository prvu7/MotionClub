package com.motionclub.backend.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class StravaActivityResponse {

    private Long id;
    private String name;

    @JsonProperty("sport_type")
    private String sportType;

    @JsonProperty("start_date")
    private Instant startDate;

    private Double distance;

    @JsonProperty("moving_time")
    private Integer movingTime;

    @JsonProperty("elapsed_time")
    private Integer elapsedTime;

    @JsonProperty("average_speed")
    private Double averageSpeed;

    @JsonProperty("total_elevation_gain")
    private Double totalElevationGain;

    @JsonProperty("average_heartrate")
    private Double averageHeartRate;

    @JsonProperty("max_heartrate")
    private Double maxHeartRate;

    private Double calories;
}
