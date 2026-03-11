package com.pawansf.sph.repo;

import com.pawansf.sph.entity.JobItemAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface JobItemAssignmentRepository extends JpaRepository<JobItemAssignment, Long> {
    List<JobItemAssignment> findByJobItemId(Long jobItemId);

    List<JobItemAssignment> findBySubContractorId(Long subContractorId);

    @Query("SELECT jia FROM JobItemAssignment jia WHERE jia.subContractor.id = :subContractorId " +
            "AND jia.status = 'COMPLETED' AND jia.completedDate IS NOT NULL " +
            "AND jia.completedDate >= :startDate AND jia.completedDate <= :endDate")
    List<JobItemAssignment> findCompletedBySubContractorAndDateRange(
            @Param("subContractorId") Long subContractorId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT jia FROM JobItemAssignment jia JOIN jia.jobItem ji JOIN ji.job j " +
            "WHERE j.id = :jobId AND jia.subContractor.id = :subContractorId")
    List<JobItemAssignment> findByJobIdAndSubContractorId(
            @Param("jobId") Long jobId,
            @Param("subContractorId") Long subContractorId);
}
