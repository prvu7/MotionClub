package com.motionclub.backend.repository;

import com.motionclub.backend.entity.Meal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MealRepository extends JpaRepository<Meal, Long> {
    List<Meal> findAllByRunnerProfileIdAndLogDateOrderByLoggedAtAsc(Long runnerProfileId, LocalDate logDate);
}
