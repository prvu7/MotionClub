package com.motionclub.backend.repository;

import com.motionclub.backend.entity.DoseActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoseActivityRepository extends JpaRepository<DoseActivity, Long> {
}
