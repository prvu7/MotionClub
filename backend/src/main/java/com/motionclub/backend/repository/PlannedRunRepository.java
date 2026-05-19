package com.motionclub.backend.repository;

import com.motionclub.backend.entity.PlannedRun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PlannedRunRepository extends JpaRepository<PlannedRun, Long> {
    List<PlannedRun> findAllByRunnerProfileIdAndPlannedDateBetweenOrderByPlannedDateAsc(Long runnerProfileId, LocalDate from, LocalDate to);
    Optional<PlannedRun> findByIdAndRunnerProfileId(Long id, Long runnerProfileId);
}
