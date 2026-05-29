package com.motionclub.backend.repository;

import com.motionclub.backend.entity.CompletedRun;
import com.motionclub.backend.repository.projection.DailyDistanceProjection;
import com.motionclub.backend.repository.projection.RunTypeBucketProjection;
import com.motionclub.backend.repository.projection.VolumeTotalsProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnalyticsRepository extends JpaRepository<CompletedRun, Long> {
    @Query("""
           SELECT COALESCE(SUM(c.distanceMeters), 0)        AS totalDistanceMeters,
                  COALESCE(SUM(c.durationSeconds), 0)       AS totalDurationSeconds,
                  COUNT(c)                                  AS runCount,
                  COALESCE(SUM(c.elevationGainMeters), 0)   AS totalElevationGainMeters
           FROM CompletedRun c
           WHERE c.runnerProfile.id = :runnerProfileId
             AND c.startedAt >= :startInclusive
             AND c.startedAt < :endExclusive
           """)
    VolumeTotalsProjection sumVolumeTotalsInRange(
            @Param("runnerProfileId") Long runnerProfileId,
            @Param("startInclusive") LocalDateTime startInclusive,
            @Param("endExclusive") LocalDateTime endExclusive);

    @Query("""
           SELECT function('DATE', c.startedAt)             AS runDate,
                  COALESCE(SUM(c.distanceMeters), 0)        AS totalDistanceMeters,
                  COUNT(c)                                  AS runCount
           FROM CompletedRun c
           WHERE c.runnerProfile.id = :runnerProfileId
             AND c.startedAt >= :startInclusive
             AND c.startedAt < :endExclusive
           GROUP BY function('DATE', c.startedAt)
           ORDER BY function('DATE', c.startedAt) ASC
           """)
    List<DailyDistanceProjection> aggregateDailyDistanceInRange(
            @Param("runnerProfileId") Long runnerProfileId,
            @Param("startInclusive") LocalDateTime startInclusive,
            @Param("endExclusive") LocalDateTime endExclusive);

    @Query("""
           SELECT c
           FROM CompletedRun c
           WHERE c.runnerProfile.id = :runnerProfileId
             AND c.startedAt >= :startInclusive
             AND c.startedAt < :endExclusive
           ORDER BY c.startedAt ASC
           """)
    List<CompletedRun> findRunsInRange(
            @Param("runnerProfileId") Long runnerProfileId,
            @Param("startInclusive") LocalDateTime startInclusive,
            @Param("endExclusive") LocalDateTime endExclusive);

    @Query("""
           SELECT c.runType                                 AS runType,
                  COUNT(c)                                  AS runCount,
                  COALESCE(SUM(c.distanceMeters), 0)        AS totalDistanceMeters
           FROM CompletedRun c
           WHERE c.runnerProfile.id = :runnerProfileId
             AND c.startedAt >= :startInclusive
             AND c.startedAt < :endExclusive
             AND c.runType IS NOT NULL
           GROUP BY c.runType
           ORDER BY COUNT(c) DESC
           """)
    List<RunTypeBucketProjection> aggregateRunTypeBucketsInRange(
            @Param("runnerProfileId") Long runnerProfileId,
            @Param("startInclusive") LocalDateTime startInclusive,
            @Param("endExclusive") LocalDateTime endExclusive);

    @Query("""
           SELECT COALESCE(SUM(COALESCE(c.rpe, 5) * c.durationSeconds / 60.0), 0.0)
           FROM CompletedRun c
           WHERE c.runnerProfile.id = :runnerProfileId
             AND c.startedAt >= :startInclusive
             AND c.startedAt < :endExclusive
           """)
    Double sumSessionRpeLoadInRange(
            @Param("runnerProfileId") Long runnerProfileId,
            @Param("startInclusive") LocalDateTime startInclusive,
            @Param("endExclusive") LocalDateTime endExclusive);

    @Query("""
           SELECT MIN(c.startedAt)
           FROM CompletedRun c
           WHERE c.runnerProfile.id = :runnerProfileId
           """)
    LocalDateTime findEarliestStartedAt(@Param("runnerProfileId") Long runnerProfileId);

    @Query("""
           SELECT COALESCE(SUM(c.distanceMeters), 0)        AS totalDistanceMeters,
                  COALESCE(SUM(c.durationSeconds), 0)       AS totalDurationSeconds,
                  COUNT(c)                                  AS runCount,
                  COALESCE(SUM(c.elevationGainMeters), 0)   AS totalElevationGainMeters
           FROM CompletedRun c
           WHERE c.runnerProfile.id = :runnerProfileId
           """)
    VolumeTotalsProjection sumVolumeTotalsAllTime(@Param("runnerProfileId") Long runnerProfileId);
}
