package com.motionclub.backend.repository;

import com.motionclub.backend.entity.RunnerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RunnerProfileRepository extends JpaRepository<RunnerProfile, Long> {

    Optional<RunnerProfile> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
}
