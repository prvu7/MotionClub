package com.motionclub.backend.repository;

import com.motionclub.backend.entity.RunSession;
import com.motionclub.backend.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RunSessionRepository extends JpaRepository<RunSession, Long> {
    List<RunSession> findAllByRunnerProfileIdOrderByDateTimeDesc(Long runnerProfileId);
    Optional<RunSession> findFirstByRunnerProfileIdAndStatusAndDateTimeBetweenOrderByDateTimeAsc(Long userId, SessionStatus status, LocalDateTime start, LocalDateTime end);
    List<RunSession> findByRunnerProfileIdAndStatusOrderByDateTimeDesc(Long userId, SessionStatus status, Pageable pageable);
    List<RunSession> findAllByRunnerProfileIdAndDateTimeBetweenOrderByDateTimeAsc(Long userId, LocalDateTime start, LocalDateTime end);
}
