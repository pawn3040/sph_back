package com.pawansf.sph.repo;

import com.pawansf.sph.entity.DailyProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DailyProgressRepository extends JpaRepository<DailyProgress, Long> {
    List<DailyProgress> findByJobItemAssignmentId(Long jobItemAssignmentId);
}
