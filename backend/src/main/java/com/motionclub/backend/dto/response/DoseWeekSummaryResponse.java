package com.motionclub.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoseWeekSummaryResponse {
    private LocalDate from;
    private LocalDate to;
    private int dopamineCount;
    private int oxytocinCount;
    private int serotoninCount;
    private int endorphinCount;
    private int totalLogs;
}
