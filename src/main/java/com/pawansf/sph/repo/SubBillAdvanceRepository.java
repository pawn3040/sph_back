package com.pawansf.sph.repo;

import com.pawansf.sph.entity.SubBillAdvance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubBillAdvanceRepository extends JpaRepository<SubBillAdvance, Long> {
    List<SubBillAdvance> findBySubBillId(Long subBillId);
}
