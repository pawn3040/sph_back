package com.pawansf.sph.repo;

import com.pawansf.sph.entity.AdvancePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AdvancePaymentRepository extends JpaRepository<AdvancePayment, Long> {
    List<AdvancePayment> findBySubContractorIdAndCompanyId(Long subContractorId, Long companyId);

    List<AdvancePayment> findBySubContractorIdAndCompanyIdAndPaymentDateBetween(
            Long subContractorId, Long companyId, LocalDate startDate, LocalDate endDate);

    List<AdvancePayment> findBySubContractorIdAndCompanyIdAndPaymentDateLessThanEqual(
            Long subContractorId, Long companyId, LocalDate endDate);
}
