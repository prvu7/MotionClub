package com.motionclub.backend.controller;

import com.motionclub.backend.dto.request.PersonalRecordRequest;
import com.motionclub.backend.dto.response.PersonalRecordResponse;
import com.motionclub.backend.security.services.UserDetailsImpl;
import com.motionclub.backend.service.PersonalRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pr")
@RequiredArgsConstructor
public class PersonalRecordController {

    private final PersonalRecordService personalRecordService;

    @PostMapping
    public ResponseEntity<PersonalRecordResponse> logPersonalRecord(@AuthenticationPrincipal UserDetailsImpl userDetails, @Valid @RequestBody PersonalRecordRequest request) {
        PersonalRecordResponse response = personalRecordService.logPersonalRecord(userDetails.getId(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PersonalRecordResponse>> getPersonalRecords(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<PersonalRecordResponse> response = personalRecordService.getPersonalRecords(userDetails.getId());
        return ResponseEntity.ok(response);
    }
}
