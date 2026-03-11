package com.pawansf.sph.controller;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.User;
import com.pawansf.sph.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    // Global items - accessible to all
    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllItems() {
        List<ItemResponse> items = itemService.getAllItems();
        return ResponseEntity.ok(ApiResponse.success("All items", items));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createItem(Authentication authentication,
            @RequestBody ItemRequest request) {
        User user = (User) authentication.getPrincipal();
        ItemResponse response = itemService.createItem(user, request);
        return ResponseEntity.ok(ApiResponse.success("Item created", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateItem(Authentication authentication,
            @PathVariable Long id,
            @RequestBody ItemRequest request) {
        User user = (User) authentication.getPrincipal();
        ItemResponse response = itemService.updateItem(user, id, request);
        return ResponseEntity.ok(ApiResponse.success("Item updated", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteItem(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        itemService.deleteItem(user, id);
        return ResponseEntity.ok(ApiResponse.success("Item deleted"));
    }

    // Company-specific items
    @GetMapping("/company")
    public ResponseEntity<ApiResponse> getCompanyItems(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<CompanyItemResponse> items = itemService.getCompanyItems(user);
        return ResponseEntity.ok(ApiResponse.success("Company items", items));
    }

    @PostMapping("/company")
    public ResponseEntity<ApiResponse> addCompanyItem(Authentication authentication,
            @RequestBody CompanyItemRequest request) {
        User user = (User) authentication.getPrincipal();
        CompanyItemResponse response = itemService.addCompanyItem(user, request);
        return ResponseEntity.ok(ApiResponse.success("Company item added", response));
    }

    @PutMapping("/company/{id}")
    public ResponseEntity<ApiResponse> updateCompanyItem(Authentication authentication,
            @PathVariable Long id,
            @RequestBody CompanyItemRequest request) {
        User user = (User) authentication.getPrincipal();
        CompanyItemResponse response = itemService.updateCompanyItem(user, id, request);
        return ResponseEntity.ok(ApiResponse.success("Company item updated", response));
    }

    @DeleteMapping("/company/{id}")
    public ResponseEntity<ApiResponse> deleteCompanyItem(Authentication authentication, @PathVariable Long id) {
        User user = (User) authentication.getPrincipal();
        itemService.deleteCompanyItem(user, id);
        return ResponseEntity.ok(ApiResponse.success("Company item deleted"));
    }
}
