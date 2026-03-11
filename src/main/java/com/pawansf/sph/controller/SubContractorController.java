package com.pawansf.sph.controller;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.User;
import com.pawansf.sph.service.SubContractorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sub-contractors")
@RequiredArgsConstructor
public class SubContractorController {

    private final SubContractorService subContractorService;

    @PostMapping
    public ResponseEntity<ApiResponse> create(Authentication authentication,
            @RequestBody SubContractorRequest request) {
        User user = (User) authentication.getPrincipal();
        SubContractorResponse response = subContractorService.create(user, request);
        return ResponseEntity.ok(ApiResponse.success("Sub contractor created", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAll(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<SubContractorResponse> responses = subContractorService.getAll(user);
        return ResponseEntity.ok(ApiResponse.success("Sub contractors list", responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        SubContractorResponse response = subContractorService.getById(user, id);
        return ResponseEntity.ok(ApiResponse.success("Sub contractor details", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(Authentication authentication,
            @PathVariable Long id,
            @RequestBody SubContractorRequest request) {
        User user = (User) authentication.getPrincipal();
        SubContractorResponse response = subContractorService.update(user, id, request);
        return ResponseEntity.ok(ApiResponse.success("Sub contractor updated", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        subContractorService.delete(user, id);
        return ResponseEntity.ok(ApiResponse.success("Sub contractor deleted"));
    }

    @PostMapping("/advance")
    public ResponseEntity<ApiResponse> addAdvance(Authentication authentication,
            @RequestBody AdvancePaymentRequest request) {
        User user = (User) authentication.getPrincipal();
        AdvancePaymentResponse response = subContractorService.addAdvance(user, request);
        return ResponseEntity.ok(ApiResponse.success("Advance payment recorded", response));
    }

    @GetMapping("/{id}/advances")
    public ResponseEntity<ApiResponse> getAdvances(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        List<AdvancePaymentResponse> responses = subContractorService.getAdvances(user, id);
        return ResponseEntity.ok(ApiResponse.success("Advance payments list", responses));
    }
}
