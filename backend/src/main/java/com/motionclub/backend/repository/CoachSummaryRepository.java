package com.motionclub.backend.repository;

import com.motionclub.backend.entity.CoachSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface CoachSummaryRepository extends JpaRepository<CoachSummary, Integer> {
    Optional<CoachSummary> findByRunnerProfileIdAndSummaryDate(Long runnerProfileId, LocalDate summaryDate);
    boolean existsByRunnerProfileIdAndSummaryDate(Long runnerProfileId, LocalDate summaryDate);
}
