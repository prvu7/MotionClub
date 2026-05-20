package com.motionclub.backend.repository;

import com.motionclub.backend.entity.CompletedRun;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface CompletedRunRepository extends JpaRepository<CompletedRun, Long> {
    Slice<CompletedRun> findAllByRunnerProfileIdOrderByStartedAtDesc(Long runnerProfileId, Pageable pageable);
    @Query("""
           SELECT c.stravaActivityId
           FROM CompletedRun c
           WHERE c.runnerProfile.id = :runnerProfileId
             AND c.stravaActivityId IN :stravaActivityIds
           """)
    List<Long> findExistingStravaActivityIds(@Param("runnerProfileId") Long runnerProfileId, @Param("stravaActivityIds") Set<Long> stravaActivityIds);
    Optional<CompletedRun> findByIdAndRunnerProfileId(Long id, Long runnerProfileId);
}
