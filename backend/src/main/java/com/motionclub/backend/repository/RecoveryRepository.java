package com.motionclub.backend.repository;

import com.motionclub.backend.entity.Recovery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecoveryRepository extends JpaRepository<Recovery, Long> {
    List<Recovery> findAllByRunnerProfileIdOrderByDateDesc(Long runnerProfileId);
    Optional<Recovery> findByRunnerProfileIdAndDate(Long runnerProfileId, LocalDate date);
    List<Recovery> findAllByRunnerProfileIdAndDateBetweenOrderByDateAsc(Long runnerProfileId, LocalDate startDate, LocalDate endDate);
}
