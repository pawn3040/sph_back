package com.pawansf.sph.repo;

import com.pawansf.sph.entity.SubContractor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubContractorRepository extends JpaRepository<SubContractor, Long> {
    List<SubContractor> findByCompanyId(Long companyId);
}
