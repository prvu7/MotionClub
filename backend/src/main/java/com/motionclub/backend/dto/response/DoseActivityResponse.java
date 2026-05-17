package com.motionclub.backend.dto.response;

import com.motionclub.backend.entity.HormoneType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoseActivityResponse {
    private Long id;
    private HormoneType hormoneType;
    private String activityName;
    private String description;
    private String category;
}
