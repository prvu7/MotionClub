package com.motionclub.backend.controller;

import com.motionclub.backend.dto.response.StreakCalendarDayResponse;
import com.motionclub.backend.dto.response.StreakResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.StreakService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/streaks")
@RequiredArgsConstructor
public class StreakController {

    private final StreakService streakService;

    @GetMapping
    public ResponseEntity<StreakResponse> getStreakData(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        StreakResponse response = streakService.getStreakData(userDetails.getId(), LocalDate.now());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/calendar")
    public ResponseEntity<List<StreakCalendarDayResponse>> getCalendar(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month) {

        List<StreakCalendarDayResponse> response = streakService.getCalendar(userDetails.getId(), month);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/rest-day")
    public ResponseEntity<StreakResponse> markRestDay(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        LocalDate today = LocalDate.now();
        streakService.markRestDay(userDetails.getId(), today);
        StreakResponse response = streakService.getStreakData(userDetails.getId(), today);
        return ResponseEntity.ok(response);
    }
}
