package com.motionclub.backend.repository;

import com.motionclub.backend.entity.DoseLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DoseLogRepository extends JpaRepository<DoseLog, Long> {
    List<DoseLog> findAllByRunnerProfileIdAndLogDateOrderByLoggedAtAsc(Long runnerProfileId, LocalDate logDate);
    List<DoseLog> findAllByRunnerProfileIdAndLogDateBetween(Long runnerProfileId, LocalDate from, LocalDate to);
}
