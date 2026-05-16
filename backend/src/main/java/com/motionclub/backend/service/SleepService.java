package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.SleepRequest;
import com.motionclub.backend.dto.response.SleepResponse;
import com.motionclub.backend.entity.ActivityType;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.entity.Sleep;
import com.motionclub.backend.repository.RunnerProfileRepository;
import com.motionclub.backend.repository.SleepRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SleepService {

    private final SleepRepository sleepRepository;
    private final RunnerProfileRepository runnerProfileRepository;
    private final StreakService streakService;

    @Transactional
    public SleepResponse logSleep(Long userId, SleepRequest request) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner Profile not found."));

        if (sleepRepository.findByRunnerProfileIdAndLogDate(profile.getId(), request.getLogDate()).isPresent()) {
            throw new RuntimeException("A sleep log already exists for this date.");
        }

        long minutesSlept = Duration.between(request.getSleepStart(), request.getSleepEnd()).toMinutes();

        if (minutesSlept  < 0) {
            throw new RuntimeException("Sleep end time must be after sleep start time.");
        }

        Sleep sleep = new Sleep();
        sleep.setRunnerProfile(profile);
        sleep.setLogDate(request.getLogDate());
        sleep.setSleepStart(request.getSleepStart());
        sleep.setSleepEnd(request.getSleepEnd());
        sleep.setDurationMinutes((int) minutesSlept);
        sleep.setSleepQuality(request.getSleepQuality());
        sleep.setNotes(request.getNotes());

        Sleep savedSleep = sleepRepository.save(sleep);
        streakService.logActivity(profile.getId(), request.getLogDate(), ActivityType.SLEEP);
        return mapToResponse(savedSleep);
    }

    @Transactional
    public SleepResponse updateSleep(Long userId, Long sleepId, SleepRequest request) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner Profile not found."));

        Sleep sleep = sleepRepository.findById(sleepId)
                .orElseThrow(() -> new RuntimeException("Sleep log not found."));

        if (!sleep.getRunnerProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("You do not own this sleep log.");
        }

        if (!sleep.getLogDate().equals(request.getLogDate())) {
            sleepRepository.findByRunnerProfileIdAndLogDate(profile.getId(), request.getLogDate())
                    .ifPresent(existing -> {
                        throw new RuntimeException("A sleep log already exists for this date.");
                    });
        }

        long minutesSlept = Duration.between(request.getSleepStart(), request.getSleepEnd()).toMinutes();
        if (minutesSlept < 0) {
            throw new RuntimeException("Sleep end time must be after sleep start time.");
        }

        sleep.setLogDate(request.getLogDate());
        sleep.setSleepStart(request.getSleepStart());
        sleep.setSleepEnd(request.getSleepEnd());
        sleep.setDurationMinutes((int) minutesSlept);
        sleep.setSleepQuality(request.getSleepQuality());
        sleep.setNotes(request.getNotes());

        return mapToResponse(sleepRepository.save(sleep));
    }

    @Transactional
    public void deleteSleep(Long userId, Long sleepId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Runner Profile not found."));

        Sleep sleep = sleepRepository.findById(sleepId)
                .orElseThrow(() -> new RuntimeException("Sleep log not found."));

        if (!sleep.getRunnerProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("You do not own this sleep log.");
        }
        sleepRepository.delete(sleep);
    }

    @Transactional(readOnly = true)
    public List<SleepResponse> getSleepHistory(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found."));

        return sleepRepository.findAllByRunnerProfileIdOrderByLogDateDesc(profile.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SleepResponse getSleepByDate(Long userId, LocalDate date) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found."));

        return sleepRepository.findByRunnerProfileIdAndLogDate(profile.getId(), date)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public SleepResponse getLatestSleep(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found."));

        return sleepRepository
                .findFirstByRunnerProfileIdOrderByLogDateDesc(profile.getId())
                .map(this::mapToResponse)
                .orElse(null);
    }

    public List<SleepResponse> getLastWeekSleep(Long userId) {
        RunnerProfile profile = runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found."));
        
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(6);
        return sleepRepository
                .findByRunnerProfileIdAndLogDateBetweenOrderByLogDateAsc(profile.getId(), weekAgo, today)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private SleepResponse mapToResponse(Sleep sleep) {
        return SleepResponse.builder()
                .id(sleep.getId())
                .logDate(sleep.getLogDate())
                .sleepStart(sleep.getSleepStart())
                .sleepEnd(sleep.getSleepEnd())
                .durationMinutes(sleep.getDurationMinutes())
                .sleepQuality(sleep.getSleepQuality())
                .notes(sleep.getNotes())
                .build();
    }
}
