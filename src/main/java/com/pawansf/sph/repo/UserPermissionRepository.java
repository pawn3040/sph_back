package com.pawansf.sph.repo;

import com.pawansf.sph.entity.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {
    List<UserPermission> findByUserId(Long userId);

    Optional<UserPermission> findByUserIdAndResource(Long userId, UserPermission.ResourceType resource);

    void deleteByUserId(Long userId);
}
