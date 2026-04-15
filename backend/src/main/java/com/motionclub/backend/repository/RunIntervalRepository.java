package com.motionclub.backend.repository;

import com.motionclub.backend.entity.RunInterval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RunIntervalRepository extends JpaRepository<RunInterval, Long> {
}
