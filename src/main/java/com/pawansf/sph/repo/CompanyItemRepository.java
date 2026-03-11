package com.pawansf.sph.repo;

import com.pawansf.sph.entity.CompanyItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyItemRepository extends JpaRepository<CompanyItem, Long> {
    List<CompanyItem> findByCompanyId(Long companyId);

    Optional<CompanyItem> findByCompanyIdAndItemId(Long companyId, Long itemId);

    boolean existsByCompanyIdAndItemId(Long companyId, Long itemId);
}
