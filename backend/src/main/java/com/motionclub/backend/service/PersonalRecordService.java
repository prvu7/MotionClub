package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.PersonalRecordRequest;
import com.motionclub.backend.dto.response.PersonalRecordResponse;
import com.motionclub.backend.entity.PersonalRecord;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.repository.PersonalRecordRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonalRecordService {

    private final PersonalRecordRepository personalRecordRepository;
    private final RunnerProfileRepository runnerProfileRepository;

    @Transactional
    public PersonalRecordResponse logPersonalRecord(Long userId, PersonalRecordRequest request) {
        RunnerProfile runner = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        PersonalRecord pr = new PersonalRecord();
        pr.setRunnerProfile(runner);
        pr.setRaceDistance(request.getRaceDistance());
        pr.setDurationSeconds(request.getDurationSeconds());
        pr.setPacePerKm(request.getPaceSecondsPerKm());
        pr.setAchievedOn(request.getAchievedOn());
        pr.setRaceName(request.getRaceName());
        pr.setLocation(request.getLocation());
        pr.setNotes(request.getNotes());

        PersonalRecord savedPr = personalRecordRepository.save(pr);
        return mapToResponse(savedPr);
    }

    @Transactional(readOnly = true)
    public List<PersonalRecordResponse> getPersonalRecords(Long userId) {
        RunnerProfile runner = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner profile not found."));

        return personalRecordRepository.findAllByRunnerProfileIdOrderByAchievedOnDesc(runner.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PersonalRecordResponse mapToResponse(PersonalRecord pr) {
        return PersonalRecordResponse.builder()
                .id(pr.getId())
                .raceDistance(pr.getRaceDistance())
                .durationSeconds(pr.getDurationSeconds())
                .paceSecondsPerKm(pr.getPacePerKm())
                .achievedOn(pr.getAchievedOn())
                .raceName(pr.getRaceName())
                .location(pr.getLocation())
                .notes(pr.getNotes())
                .build();
    }
}
