package com.motionclub.backend.repository;

import com.motionclub.backend.entity.Meal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MealRepository extends JpaRepository<Meal, Long> {
    List<Meal> findAllByRunnerProfileIdAndLogDateOrderByLoggedAtAsc(Long runnerProfileId, LocalDate logDate);
    Optional<Meal> findByIdAndRunnerProfileId(Long id, Long runnerProfileId);
}
