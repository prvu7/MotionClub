package com.motionclub.backend.repository;

import com.motionclub.backend.entity.FavoriteMeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteMealRepository extends JpaRepository<FavoriteMeal, Long> {
    List<FavoriteMeal> findAllByRunnerProfileIdOrderByCreatedAtDesc(Long runnerProfileId);
    long countByRunnerProfileId(Long runnerProfileId);
    Optional<FavoriteMeal> findByIdAndRunnerProfileId(Long id, Long runnerProfileId);
    Optional<FavoriteMeal> findByRunnerProfileIdAndFoodNameIgnoreCase(Long runnerProfileId, String foodName);
}
