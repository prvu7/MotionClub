package com.motionclub.backend.repository;

import com.motionclub.backend.entity.ReadinessScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReadinessScoreRepository extends JpaRepository<ReadinessScore, Long> {
    Optional<ReadinessScore> findByRunnerProfileIdAndDate(Long runnerProfileId, LocalDate date);
    List<ReadinessScore> findAllByRunnerProfileIdOrderByDateDesc(Long runnerProfileId);
    List<ReadinessScore> findByRunnerProfileIdAndDateBetweenOrderByDateAsc(Long runnerProfileId, LocalDate start, LocalDate end);
}
