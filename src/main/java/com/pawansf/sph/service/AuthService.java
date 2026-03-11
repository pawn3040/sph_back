package com.pawansf.sph.service;

import com.pawansf.sph.config.JwtTokenProvider;
import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.*;
import com.pawansf.sph.exception.BadRequestException;
import com.pawansf.sph.exception.ResourceNotFoundException;
import com.pawansf.sph.repo.CompanyRepository;
import com.pawansf.sph.repo.UserPermissionRepository;
import com.pawansf.sph.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final UserPermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getUserEmail())) {
            throw new BadRequestException("Email already exists");
        }

        // Create company
        Company company = Company.builder()
                .name(request.getCompanyName())
                .address(request.getCompanyAddress())
                .phone(request.getCompanyPhone())
                .email(request.getCompanyEmail())
                .registrationNo(request.getCompanyRegistrationNo())
                .build();
        company = companyRepository.save(company);

        // Create admin user
        User user = User.builder()
                .company(company)
                .name(request.getUserName())
                .email(request.getUserEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .designation(request.getDesignation())
                .isAdmin(true)
                .build();
        user = userRepository.save(user);

        // Grant all permissions to admin
        for (UserPermission.ResourceType resource : UserPermission.ResourceType.values()) {
            UserPermission permission = UserPermission.builder()
                    .user(user)
                    .resource(resource)
                    .canAdd(true)
                    .canShow(true)
                    .canEdit(true)
                    .canDelete(true)
                    .build();
            permissionRepository.save(permission);
        }

        String token = tokenProvider.generateToken(user.getId(), user.getEmail(), company.getId());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .userName(user.getName())
                .email(user.getEmail())
                .companyId(company.getId())
                .companyName(company.getName())
                .isAdmin(true)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        String token = tokenProvider.generateToken(user.getId(), user.getEmail(), user.getCompany().getId());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .userName(user.getName())
                .email(user.getEmail())
                .companyId(user.getCompany().getId())
                .companyName(user.getCompany().getName())
                .isAdmin(user.isAdmin())
                .build();
    }
}
