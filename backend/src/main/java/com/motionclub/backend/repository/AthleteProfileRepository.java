package com.motionclub.backend.repository;

import com.motionclub.backend.entity.AthleteProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AthleteProfileRepository extends JpaRepository<AthleteProfile, Long> {

    Optional<AthleteProfile> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
}
