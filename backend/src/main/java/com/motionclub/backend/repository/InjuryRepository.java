package com.motionclub.backend.repository;

import com.motionclub.backend.entity.Injury;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InjuryRepository extends JpaRepository<Injury, Long> {
    List<Injury> findAllByRunnerProfileIdOrderByOccurredOnDesc(Long runnerProfileId);
    List<Injury> findAllByRunnerProfileIdAndIsActiveTrue(Long runnerProfileId);
}
