package com.motionclub.backend.repository;

import com.motionclub.backend.entity.CompletedRun;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface CompletedRunRepository extends JpaRepository<CompletedRun, Long> {
    Slice<CompletedRun> findAllByRunnerProfileIdOrderByStartedAtDesc(Long runnerProfileId, Pageable pageable);
    List<CompletedRun> findByRunnerProfileIdAndStartedAtBetween(Long runnerProfileId, LocalDateTime start, LocalDateTime end);
    @Query("""
           SELECT c.stravaActivityId
           FROM CompletedRun c
           WHERE c.runnerProfile.id = :runnerProfileId
             AND c.stravaActivityId IN :stravaActivityIds
           """)
    List<Long> findExistingStravaActivityIds(@Param("runnerProfileId") Long runnerProfileId, @Param("stravaActivityIds") Set<Long> stravaActivityIds);
    Optional<CompletedRun> findByIdAndRunnerProfileId(Long id, Long runnerProfileId);
    long countByRunnerProfileIdAndStartedAtBetween(Long runnerProfileId, LocalDateTime start, LocalDateTime end);
    Slice<CompletedRun> findAllByRunnerProfileIdAndStartedAtGreaterThanEqualOrderByStartedAtDesc(Long runnerProfileId, LocalDateTime since, Pageable pageable);
}
