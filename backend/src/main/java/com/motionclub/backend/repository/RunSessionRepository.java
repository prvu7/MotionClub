package com.motionclub.backend.repository;

import com.motionclub.backend.entity.RunSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RunSessionRepository extends JpaRepository<RunSession, Long> {

    List<RunSession> findAllByAthleteProfileIdOrderByDateTimeDesc(Long athleteProfileId);
}
