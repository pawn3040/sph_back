package com.pawansf.sph.repo;

import com.pawansf.sph.entity.SubBillItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubBillItemRepository extends JpaRepository<SubBillItem, Long> {
    List<SubBillItem> findBySubBillId(Long subBillId);
}
