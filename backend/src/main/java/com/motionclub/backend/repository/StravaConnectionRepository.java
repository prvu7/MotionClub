package com.motionclub.backend.repository;

import com.motionclub.backend.entity.StravaConnection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StravaConnectionRepository extends JpaRepository<StravaConnection, Long> {
    Optional<StravaConnection> findByRunnerProfileId(Long runnerProfileId);
    boolean existsByRunnerProfileId(Long runnerProfileId);
    void deleteByRunnerProfileId(Long runnerProfileId);
}
