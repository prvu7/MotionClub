package com.motionclub.backend.repository;

import com.motionclub.backend.entity.StreakLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StreakLogRepository extends JpaRepository<StreakLog, Long> {
     Optional<StreakLog> findByRunnerProfileIdAndLogDate(Long runnerProfileId, LocalDate logDate);
     List<StreakLog> findByRunnerProfileIdAndLogDateBetween(Long runnerProfileId, LocalDate startDate, LocalDate endDate);
}
