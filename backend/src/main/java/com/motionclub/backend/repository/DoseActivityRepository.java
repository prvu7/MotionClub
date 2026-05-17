package com.motionclub.backend.repository;

import com.motionclub.backend.entity.DoseActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DoseActivityRepository extends JpaRepository<DoseActivity, Long> {
    List<DoseActivity> findAllByIsActiveTrueOrderByHormoneTypeAscActivityNameAsc();
}
