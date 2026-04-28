package com.motionclub.backend.repository;

import com.motionclub.backend.entity.Streak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StreakRepository extends JpaRepository<Streak, Long> {
     Optional<Streak> findByRunnerProfileId(Long runnerProfileId);
}
