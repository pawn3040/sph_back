package com.pawansf.sph.controller;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.User;
import com.pawansf.sph.service.SubBillService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sub-bills")
@RequiredArgsConstructor
public class SubBillController {

    private final SubBillService subBillService;

    @GetMapping("/preview")
    public ResponseEntity<ApiResponse> previewBill(
            Authentication authentication,
            @RequestParam Long subContractorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        User user = (User) authentication.getPrincipal();
        SubBillResponse response = subBillService.previewBill(user, subContractorId, endDate);
        return ResponseEntity.ok(ApiResponse.success("Bill preview", response));
    }

    @PostMapping("/finalize")
    public ResponseEntity<ApiResponse> finalizeBill(
            Authentication authentication,
            @RequestParam Long subContractorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BigDecimal partialPayment) {
        User user = (User) authentication.getPrincipal();
        SubBillResponse response = subBillService.finalizeBill(user, subContractorId, endDate, partialPayment);
        return ResponseEntity.ok(ApiResponse.success("Bill finalized", response));
    }

    @GetMapping("/history/{subContractorId}")
    public ResponseEntity<ApiResponse> getBillHistory(Authentication authentication,
            @PathVariable Long subContractorId) {
        User user = (User) authentication.getPrincipal();
        List<SubBillResponse> responses = subBillService.getBillHistory(user, subContractorId);
        return ResponseEntity.ok(ApiResponse.success("Bill history", responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getBill(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        SubBillResponse response = subBillService.getBill(user, id);
        return ResponseEntity.ok(ApiResponse.success("Bill details", response));
    }
}
