package com.pawansf.sph.service;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.*;
import com.pawansf.sph.exception.BadRequestException;
import com.pawansf.sph.exception.ResourceNotFoundException;
import com.pawansf.sph.repo.UserPermissionRepository;
import com.pawansf.sph.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserPermissionRepository permissionRepository;
    private final PermissionService permissionService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createUser(User creator, CreateUserRequest request) {
        permissionService.checkPermission(creator, UserPermission.ResourceType.USERS, "add");

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        // Validate permissions that creator wants to grant
        if (request.getPermissions() != null) {
            for (PermissionDto pd : request.getPermissions()) {
                UserPermission.ResourceType rt = UserPermission.ResourceType.valueOf(pd.getResource());
                permissionService.validatePermissionGrant(creator, rt,
                        pd.isCanAdd(), pd.isCanShow(), pd.isCanEdit(), pd.isCanDelete());
            }
        }

        User user = User.builder()
                .company(creator.getCompany())
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .employeeId(request.getEmployeeId())
                .designation(request.getDesignation())
                .isAdmin(false)
                .createdBy(creator)
                .build();
        user = userRepository.save(user);

        // Save permissions
        if (request.getPermissions() != null) {
            for (PermissionDto pd : request.getPermissions()) {
                UserPermission permission = UserPermission.builder()
                        .user(user)
                        .resource(UserPermission.ResourceType.valueOf(pd.getResource()))
                        .canAdd(pd.isCanAdd())
                        .canShow(pd.isCanShow())
                        .canEdit(pd.isCanEdit())
                        .canDelete(pd.isCanDelete())
                        .build();
                permissionRepository.save(permission);
            }
        }

        return mapToResponse(user);
    }

    public List<UserResponse> getUsers(User currentUser) {
        permissionService.checkPermission(currentUser, UserPermission.ResourceType.USERS, "show");
        List<User> users = userRepository.findByCompanyId(currentUser.getCompany().getId());
        return users.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public UserResponse getUser(User currentUser, Long userId) {
        permissionService.checkPermission(currentUser, UserPermission.ResourceType.USERS, "show");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        validateSameCompany(currentUser, user);
        return mapToResponse(user);
    }

    @Transactional
    public UserResponse updateUser(User currentUser, Long userId, CreateUserRequest request) {
        permissionService.checkPermission(currentUser, UserPermission.ResourceType.USERS, "edit");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        validateSameCompany(currentUser, user);

        user.setName(request.getName());
        user.setEmployeeId(request.getEmployeeId());
        user.setDesignation(request.getDesignation());

        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        // Update permissions
        if (request.getPermissions() != null) {
            for (PermissionDto pd : request.getPermissions()) {
                UserPermission.ResourceType rt = UserPermission.ResourceType.valueOf(pd.getResource());
                permissionService.validatePermissionGrant(currentUser, rt,
                        pd.isCanAdd(), pd.isCanShow(), pd.isCanEdit(), pd.isCanDelete());
            }

            permissionRepository.deleteByUserId(userId);
            for (PermissionDto pd : request.getPermissions()) {
                UserPermission permission = UserPermission.builder()
                        .user(user)
                        .resource(UserPermission.ResourceType.valueOf(pd.getResource()))
                        .canAdd(pd.isCanAdd())
                        .canShow(pd.isCanShow())
                        .canEdit(pd.isCanEdit())
                        .canDelete(pd.isCanDelete())
                        .build();
                permissionRepository.save(permission);
            }
        }

        user = userRepository.save(user);
        return mapToResponse(user);
    }

    @Transactional
    public void deleteUser(User currentUser, Long userId) {
        permissionService.checkPermission(currentUser, UserPermission.ResourceType.USERS, "delete");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        validateSameCompany(currentUser, user);
        if (user.isAdmin()) {
            throw new BadRequestException("Cannot delete admin user");
        }
        userRepository.delete(user);
    }

    public UserResponse getCurrentUser(User user) {
        return mapToResponse(user);
    }

    private void validateSameCompany(User currentUser, User targetUser) {
        if (!currentUser.getCompany().getId().equals(targetUser.getCompany().getId())) {
            throw new ResourceNotFoundException("User not found");
        }
    }

    private UserResponse mapToResponse(User user) {
        List<UserPermission> permissions = permissionRepository.findByUserId(user.getId());
        List<PermissionDto> permDtos = permissions.stream()
                .map(p -> PermissionDto.builder()
                        .resource(p.getResource().name())
                        .canAdd(p.isCanAdd())
                        .canShow(p.isCanShow())
                        .canEdit(p.isCanEdit())
                        .canDelete(p.isCanDelete())
                        .build())
                .collect(Collectors.toList());

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .employeeId(user.getEmployeeId())
                .designation(user.getDesignation())
                .isAdmin(user.isAdmin())
                .createdById(user.getCreatedBy() != null ? user.getCreatedBy().getId() : null)
                .createdByName(user.getCreatedBy() != null ? user.getCreatedBy().getName() : null)
                .permissions(permDtos)
                .createdAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null)
                .build();
    }
}
