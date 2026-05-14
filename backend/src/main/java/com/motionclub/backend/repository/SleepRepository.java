package com.motionclub.backend.repository;

import com.motionclub.backend.entity.Sleep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SleepRepository extends JpaRepository<Sleep, Long> {
    List<Sleep> findAllByRunnerProfileIdOrderByLogDateDesc(Long runnerProfileId);
    Optional<Sleep> findByRunnerProfileIdAndLogDate(Long runnerProfileId, LocalDate logDate);
    Optional<Sleep> findFirstByRunnerProfileIdOrderByLogDateDesc(Long userId);
    List<Sleep> findByRunnerProfileIdAndLogDateBetweenOrderByLogDateAsc(Long userId, LocalDate start, LocalDate end);
}
