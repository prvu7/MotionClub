package com.motionclub.backend.repository;

import com.motionclub.backend.entity.NutritionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface NutritionPlanRepository extends JpaRepository<NutritionPlan, Long> {
    List<NutritionPlan> findAllByRunnerProfileIdOrderByEffectiveFromDesc(Long runnerProfileId);
    Optional<NutritionPlan> findByRunnerProfileIdAndIsActiveTrue(Long runnerProfileId);

    @Query("""
            SELECT p FROM NutritionPlan p
            WHERE p.runnerProfile.id = :runnerProfileId
              AND p.effectiveFrom <= :date
              AND (p.effectiveTo IS NULL OR p.effectiveTo >= :date)
            """)
    Optional<NutritionPlan> findPlanEffectiveOnDate(
            @Param("runnerProfileId") Long runnerProfileId,
            @Param("date") LocalDate date);
}
