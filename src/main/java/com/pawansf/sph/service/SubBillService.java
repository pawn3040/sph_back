package com.pawansf.sph.service;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.*;
import com.pawansf.sph.exception.BadRequestException;
import com.pawansf.sph.exception.ResourceNotFoundException;
import com.pawansf.sph.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubBillService {

    private final SubBillRepository subBillRepository;
    private final SubBillItemRepository subBillItemRepository;
    private final SubBillAdvanceRepository subBillAdvanceRepository;
    private final SubContractorRepository subContractorRepository;
    private final JobItemAssignmentRepository assignmentRepository;
    private final AdvancePaymentRepository advancePaymentRepository;
    private final PermissionService permissionService;

    /**
     * Preview or generate a sub bill for a subcontractor.
     * Start date = last finalized bill end date (or subcontractor join date if
     * first bill)
     * End date = requested date (or current date)
     */
    public SubBillResponse previewBill(User user, Long subContractorId, LocalDate endDate) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_BILL, "show");

        SubContractor sc = subContractorRepository.findById(subContractorId)
                .orElseThrow(() -> new ResourceNotFoundException("Sub contractor not found"));

        if (!sc.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Sub contractor not found");
        }

        if (endDate == null)
            endDate = LocalDate.now();

        // Find start date from last finalized bill
        LocalDate startDate = getStartDate(sc, user.getCompany().getId());

        // Get past bill balance
        BigDecimal pastBillBalance = getPastBillBalance(sc.getId(), user.getCompany().getId());

        return generateBillData(sc, user.getCompany().getId(), startDate, endDate, pastBillBalance, false);
    }

    @Transactional
    public SubBillResponse finalizeBill(User user, Long subContractorId, LocalDate endDate, BigDecimal partialPayment) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_BILL, "add");

        SubContractor sc = subContractorRepository.findById(subContractorId)
                .orElseThrow(() -> new ResourceNotFoundException("Sub contractor not found"));

        if (!sc.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Sub contractor not found");
        }

        if (endDate == null)
            endDate = LocalDate.now();

        LocalDate startDate = getStartDate(sc, user.getCompany().getId());
        BigDecimal pastBillBalance = getPastBillBalance(sc.getId(), user.getCompany().getId());

        SubBillResponse preview = generateBillData(sc, user.getCompany().getId(), startDate, endDate, pastBillBalance,
                true);

        // Create and save the bill
        SubBill bill = SubBill.builder()
                .subContractor(sc)
                .company(user.getCompany())
                .startDate(startDate)
                .endDate(endDate)
                .totalAmount(preview.getTotalAmount())
                .totalAdvance(preview.getTotalAdvance())
                .pastBillBalance(pastBillBalance)
                .partialPayment(partialPayment != null ? partialPayment : BigDecimal.ZERO)
                .isFinalized(true)
                .finalizedDate(endDate)
                .build();

        // Calculate payable
        BigDecimal payable = preview.getTotalAmount()
                .subtract(preview.getTotalAdvance())
                .subtract(pastBillBalance);
        if (partialPayment != null) {
            payable = payable.subtract(partialPayment);
        }
        // Note: payable can be negative if overpaid - this becomes past bill balance
        // for next bill
        bill.setPayableAmount(payable);

        bill = subBillRepository.save(bill);

        // Save bill items
        for (SubBillSiteGroup group : preview.getSiteGroups()) {
            for (SubBillItemDto itemDto : group.getItems()) {
                SubBillItem billItem = SubBillItem.builder()
                        .subBill(bill)
                        .siteName(group.getSiteName())
                        .itemName(itemDto.getItemName())
                        .quantity(itemDto.getQuantity())
                        .amountPerItem(itemDto.getAmountPerItem())
                        .totalAmount(itemDto.getTotalAmount())
                        .build();
                subBillItemRepository.save(billItem);
            }
        }

        // Save bill advances
        for (SubBillAdvanceDto advDto : preview.getAdvances()) {
            SubBillAdvance billAdvance = SubBillAdvance.builder()
                    .subBill(bill)
                    .amount(advDto.getAmount())
                    .paymentDate(advDto.getPaymentDate())
                    .build();
            subBillAdvanceRepository.save(billAdvance);
        }

        preview.setId(bill.getId());
        preview.setFinalized(true);
        preview.setFinalizedDate(endDate);
        preview.setPartialPayment(partialPayment != null ? partialPayment : BigDecimal.ZERO);
        preview.setPayableAmount(payable);

        return preview;
    }

    public List<SubBillResponse> getBillHistory(User user, Long subContractorId) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_BILL, "show");
        List<SubBill> bills = subBillRepository.findBySubContractorIdAndCompanyId(subContractorId,
                user.getCompany().getId());
        return bills.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public SubBillResponse getBill(User user, Long billId) {
        permissionService.checkPermission(user, UserPermission.ResourceType.SUB_BILL, "show");
        SubBill bill = subBillRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found"));
        if (!bill.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Bill not found");
        }
        return mapToResponse(bill);
    }

    private LocalDate getStartDate(SubContractor sc, Long companyId) {
        List<SubBill> lastBills = subBillRepository.findLastFinalizedBill(sc.getId(), companyId);
        if (!lastBills.isEmpty()) {
            return lastBills.get(0).getEndDate().plusDays(1);
        }
        return sc.getJoinedDate();
    }

    private BigDecimal getPastBillBalance(Long subContractorId, Long companyId) {
        List<SubBill> lastBills = subBillRepository.findLastFinalizedBill(subContractorId, companyId);
        if (!lastBills.isEmpty()) {
            SubBill lastBill = lastBills.get(0);
            // If payable amount is negative, it means overpaid -> carry forward as credit
            // If positive, it means underpaid -> carry forward as debit
            BigDecimal payable = lastBill.getPayableAmount();
            if (payable.compareTo(BigDecimal.ZERO) > 0) {
                // Still owed amount from past goes as negative (deduction from new bill)
                return payable.negate();
            } else {
                // Overpaid - this amount is a balance owed to subcontractor
                return payable;
            }
        }
        return BigDecimal.ZERO;
    }

    private SubBillResponse generateBillData(SubContractor sc, Long companyId,
            LocalDate startDate, LocalDate endDate,
            BigDecimal pastBillBalance, boolean forFinalize) {
        // Get completed assignments in this date range
        List<JobItemAssignment> completedAssignments = assignmentRepository
                .findCompletedBySubContractorAndDateRange(sc.getId(), startDate, endDate);

        // Group by site name
        Map<String, List<SubBillItemDto>> siteItemsMap = new LinkedHashMap<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (JobItemAssignment assignment : completedAssignments) {
            String siteName = assignment.getJobItem().getJob().getSiteName();
            String itemName = assignment.getJobItem().getCompanyItem().getItem().getName();
            BigDecimal costPerItem = assignment.getJobItem().getCompanyItem().getSubcontractorCost();
            int qty = assignment.getCompletedQuantity();
            BigDecimal itemTotal = costPerItem.multiply(BigDecimal.valueOf(qty));

            SubBillItemDto itemDto = SubBillItemDto.builder()
                    .itemName(itemName)
                    .quantity(qty)
                    .amountPerItem(costPerItem)
                    .totalAmount(itemTotal)
                    .build();

            siteItemsMap.computeIfAbsent(siteName, k -> new ArrayList<>()).add(itemDto);
            totalAmount = totalAmount.add(itemTotal);
        }

        List<SubBillSiteGroup> siteGroups = siteItemsMap.entrySet().stream()
                .map(e -> SubBillSiteGroup.builder()
                        .siteName(e.getKey())
                        .items(e.getValue())
                        .build())
                .collect(Collectors.toList());

        // Get advances in this period
        List<AdvancePayment> advances = advancePaymentRepository
                .findBySubContractorIdAndCompanyIdAndPaymentDateBetween(sc.getId(), companyId, startDate, endDate);

        List<SubBillAdvanceDto> advanceDtos = advances.stream()
                .map(a -> SubBillAdvanceDto.builder()
                        .paymentDate(a.getPaymentDate())
                        .amount(a.getAmount())
                        .build())
                .collect(Collectors.toList());

        BigDecimal totalAdvance = advances.stream()
                .map(AdvancePayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal payable = totalAmount.subtract(totalAdvance).add(pastBillBalance);

        return SubBillResponse.builder()
                .subContractorId(sc.getId())
                .subContractorName(sc.getName())
                .startDate(startDate)
                .endDate(endDate)
                .siteGroups(siteGroups)
                .totalAmount(totalAmount)
                .advances(advanceDtos)
                .totalAdvance(totalAdvance)
                .pastBillBalance(pastBillBalance)
                .partialPayment(BigDecimal.ZERO)
                .payableAmount(payable)
                .isFinalized(false)
                .build();
    }

    private SubBillResponse mapToResponse(SubBill bill) {
        List<SubBillItem> items = subBillItemRepository.findBySubBillId(bill.getId());
        List<SubBillAdvance> advances = subBillAdvanceRepository.findBySubBillId(bill.getId());

        // Group items by site
        Map<String, List<SubBillItemDto>> siteMap = new LinkedHashMap<>();
        for (SubBillItem item : items) {
            SubBillItemDto dto = SubBillItemDto.builder()
                    .itemName(item.getItemName())
                    .quantity(item.getQuantity())
                    .amountPerItem(item.getAmountPerItem())
                    .totalAmount(item.getTotalAmount())
                    .build();
            siteMap.computeIfAbsent(item.getSiteName(), k -> new ArrayList<>()).add(dto);
        }

        List<SubBillSiteGroup> siteGroups = siteMap.entrySet().stream()
                .map(e -> SubBillSiteGroup.builder()
                        .siteName(e.getKey())
                        .items(e.getValue())
                        .build())
                .collect(Collectors.toList());

        List<SubBillAdvanceDto> advanceDtos = advances.stream()
                .map(a -> SubBillAdvanceDto.builder()
                        .paymentDate(a.getPaymentDate())
                        .amount(a.getAmount())
                        .build())
                .collect(Collectors.toList());

        return SubBillResponse.builder()
                .id(bill.getId())
                .subContractorId(bill.getSubContractor().getId())
                .subContractorName(bill.getSubContractor().getName())
                .startDate(bill.getStartDate())
                .endDate(bill.getEndDate())
                .siteGroups(siteGroups)
                .totalAmount(bill.getTotalAmount())
                .advances(advanceDtos)
                .totalAdvance(bill.getTotalAdvance())
                .pastBillBalance(bill.getPastBillBalance())
                .partialPayment(bill.getPartialPayment())
                .payableAmount(bill.getPayableAmount())
                .isFinalized(bill.isFinalized())
                .finalizedDate(bill.getFinalizedDate())
                .build();
    }
}
