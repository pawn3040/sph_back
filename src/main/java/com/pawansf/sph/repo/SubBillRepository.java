package com.pawansf.sph.repo;

import com.pawansf.sph.entity.SubBill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubBillRepository extends JpaRepository<SubBill, Long> {
    List<SubBill> findBySubContractorIdAndCompanyId(Long subContractorId, Long companyId);

    List<SubBill> findBySubContractorIdAndCompanyIdAndIsFinalized(
            Long subContractorId, Long companyId, boolean isFinalized);

    @Query("SELECT sb FROM SubBill sb WHERE sb.subContractor.id = :subContractorId " +
            "AND sb.company.id = :companyId AND sb.isFinalized = true " +
            "ORDER BY sb.finalizedDate DESC")
    List<SubBill> findLastFinalizedBill(
            @Param("subContractorId") Long subContractorId,
            @Param("companyId") Long companyId);

    List<SubBill> findByCompanyId(Long companyId);
}
