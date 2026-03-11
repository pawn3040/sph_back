package com.pawansf.sph.service;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.*;
import com.pawansf.sph.exception.ResourceNotFoundException;
import com.pawansf.sph.repo.SubContractorRepository;
import com.pawansf.sph.repo.AdvancePaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubContractorService {

    private final SubContractorRepository subContractorRepository;
    private final AdvancePaymentRepository advancePaymentRepository;
    private final PermissionService permissionService;

    @Transactional
    public SubContractorResponse create(User user, SubContractorRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_CONTRACTORS, "add");

        SubContractor sc = SubContractor.builder()
                .company(user.getCompany())
                .name(request.getName())
                .idNumber(request.getIdNumber())
                .bankName(request.getBankName())
                .bankBranch(request.getBankBranch())
                .accountNo(request.getAccountNo())
                .joinedDate(request.getJoinedDate())
                .build();
        sc = subContractorRepository.save(sc);
        return mapToResponse(sc);
    }

    public List<SubContractorResponse> getAll(User user) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_CONTRACTORS, "show");
        return subContractorRepository.findByCompanyId(user.getCompany().getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public SubContractorResponse getById(User user, Long id) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_CONTRACTORS, "show");
        SubContractor sc = subContractorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sub contractor not found"));
        validateCompany(user, sc);
        return mapToResponse(sc);
    }

    @Transactional
    public SubContractorResponse update(User user, Long id, SubContractorRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_CONTRACTORS, "edit");
        SubContractor sc = subContractorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sub contractor not found"));
        validateCompany(user, sc);

        sc.setName(request.getName());
        sc.setIdNumber(request.getIdNumber());
        sc.setBankName(request.getBankName());
        sc.setBankBranch(request.getBankBranch());
        sc.setAccountNo(request.getAccountNo());
        sc.setJoinedDate(request.getJoinedDate());
        sc = subContractorRepository.save(sc);
        return mapToResponse(sc);
    }

    @Transactional
    public void delete(User user, Long id) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_CONTRACTORS, "delete");
        SubContractor sc = subContractorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sub contractor not found"));
        validateCompany(user, sc);
        subContractorRepository.delete(sc);
    }

    @Transactional
    public AdvancePaymentResponse addAdvance(User user, AdvancePaymentRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_CONTRACTORS, "edit");
        SubContractor sc = subContractorRepository.findById(request.getSubContractorId())
                .orElseThrow(() -> new ResourceNotFoundException("Sub contractor not found"));
        validateCompany(user, sc);

        AdvancePayment payment = AdvancePayment.builder()
                .subContractor(sc)
                .company(user.getCompany())
                .amount(request.getAmount())
                .paymentDate(request.getPaymentDate())
                .notes(request.getNotes())
                .build();
        payment = advancePaymentRepository.save(payment);

        return AdvancePaymentResponse.builder()
                .id(payment.getId())
                .subContractorId(sc.getId())
                .subContractorName(sc.getName())
                .amount(payment.getAmount())
                .paymentDate(payment.getPaymentDate())
                .notes(payment.getNotes())
                .build();
    }

    public List<AdvancePaymentResponse> getAdvances(User user, Long subContractorId) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_CONTRACTORS, "show");
        return advancePaymentRepository.findBySubContractorIdAndCompanyId(subContractorId, user.getCompany().getId())
                .stream()
                .map(p -> AdvancePaymentResponse.builder()
                        .id(p.getId())
                        .subContractorId(p.getSubContractor().getId())
                        .subContractorName(p.getSubContractor().getName())
                        .amount(p.getAmount())
                        .paymentDate(p.getPaymentDate())
                        .notes(p.getNotes())
                        .build())
                .collect(Collectors.toList());
    }

    private void validateCompany(User user, SubContractor sc) {
        if (!sc.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Sub contractor not found");
        }
    }

    private SubContractorResponse mapToResponse(SubContractor sc) {
        return SubContractorResponse.builder()
                .id(sc.getId())
                .name(sc.getName())
                .idNumber(sc.getIdNumber())
                .bankName(sc.getBankName())
                .bankBranch(sc.getBankBranch())
                .accountNo(sc.getAccountNo())
                .joinedDate(sc.getJoinedDate())
                .build();
    }
}
