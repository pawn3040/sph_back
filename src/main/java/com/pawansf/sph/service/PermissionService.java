package com.pawansf.sph.service;

import com.pawansf.sph.entity.User;
import com.pawansf.sph.entity.UserPermission;
import com.pawansf.sph.exception.PermissionDeniedException;
import com.pawansf.sph.repo.UserPermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final UserPermissionRepository permissionRepository;

    public void checkPermission(User user, UserPermission.ResourceType resource, String action) {
        if (user.isAdmin())
            return; // Admin has all permissions

        List<UserPermission> permissions = permissionRepository.findByUserId(user.getId());
        Optional<UserPermission> perm = permissions.stream()
                .filter(p -> p.getResource() == resource)
                .findFirst();

        if (perm.isEmpty()) {
            throw new PermissionDeniedException("You don't have permission to " + action + " " + resource);
        }

        UserPermission p = perm.get();

        // If can't show, can't do anything
        if (!p.isCanShow()) {
            throw new PermissionDeniedException("You don't have permission to view " + resource);
        }

        switch (action.toLowerCase()) {
            case "add":
                if (!p.isCanAdd())
                    throw new PermissionDeniedException("You don't have permission to add " + resource);
                break;
            case "edit":
                if (!p.isCanEdit())
                    throw new PermissionDeniedException("You don't have permission to edit " + resource);
                break;
            case "delete":
                if (!p.isCanDelete())
                    throw new PermissionDeniedException("You don't have permission to delete " + resource);
                break;
            case "show":
                // Already checked canShow above
                break;
        }
    }

    public boolean hasPermission(User user, UserPermission.ResourceType resource, String action) {
        if (user.isAdmin())
            return true;

        List<UserPermission> permissions = permissionRepository.findByUserId(user.getId());
        Optional<UserPermission> perm = permissions.stream()
                .filter(p -> p.getResource() == resource)
                .findFirst();

        if (perm.isEmpty())
            return false;

        UserPermission p = perm.get();
        if (!p.isCanShow())
            return false;

        return switch (action.toLowerCase()) {
            case "add" -> p.isCanAdd();
            case "edit" -> p.isCanEdit();
            case "delete" -> p.isCanDelete();
            case "show" -> true;
            default -> false;
        };
    }

    /**
     * Validates that the creator can only grant permissions they themselves have.
     * If show is false, add/edit/delete must also be false.
     */
    public void validatePermissionGrant(User creator, UserPermission.ResourceType resource,
            boolean canAdd, boolean canShow, boolean canEdit, boolean canDelete) {
        // If canShow is false, all others must be false
        if (!canShow && (canAdd || canEdit || canDelete)) {
            throw new PermissionDeniedException(
                    "Cannot grant add/edit/delete without show permission for " + resource);
        }

        if (creator.isAdmin())
            return; // Admin can grant anything

        List<UserPermission> creatorPerms = permissionRepository.findByUserId(creator.getId());
        Optional<UserPermission> creatorPerm = creatorPerms.stream()
                .filter(p -> p.getResource() == resource)
                .findFirst();

        if (creatorPerm.isEmpty()) {
            if (canShow || canAdd || canEdit || canDelete) {
                throw new PermissionDeniedException(
                        "You can't grant " + resource + " permissions you don't have");
            }
            return;
        }

        UserPermission cp = creatorPerm.get();
        if (canShow && !cp.isCanShow()) {
            throw new PermissionDeniedException(
                    "You can't grant show permission for " + resource + " because you don't have it");
        }
        if (canAdd && !cp.isCanAdd()) {
            throw new PermissionDeniedException(
                    "You can't grant add permission for " + resource + " because you don't have it");
        }
        if (canEdit && !cp.isCanEdit()) {
            throw new PermissionDeniedException(
                    "You can't grant edit permission for " + resource + " because you don't have it");
        }
        if (canDelete && !cp.isCanDelete()) {
            throw new PermissionDeniedException(
                    "You can't grant delete permission for " + resource + " because you don't have it");
        }
    }
}
