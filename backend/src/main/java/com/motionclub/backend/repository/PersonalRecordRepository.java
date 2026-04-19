package com.motionclub.backend.repository;

import com.motionclub.backend.entity.PersonalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonalRecordRepository extends JpaRepository<PersonalRecord, Long> {
    List<PersonalRecord> findAllByRunnerProfileIdOrderByAchievedOnDesc(Long runnerProfileId);
}
