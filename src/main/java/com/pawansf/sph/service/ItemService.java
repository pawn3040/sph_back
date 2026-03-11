package com.pawansf.sph.service;

import com.pawansf.sph.dto.*;
import com.pawansf.sph.entity.*;
import com.pawansf.sph.exception.BadRequestException;
import com.pawansf.sph.exception.ResourceNotFoundException;
import com.pawansf.sph.repo.ItemRepository;
import com.pawansf.sph.repo.CompanyItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final CompanyItemRepository companyItemRepository;
    private final PermissionService permissionService;

    // Global items - visible to all
    public List<ItemResponse> getAllItems() {
        return itemRepository.findAll().stream()
                .map(this::mapToItemResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ItemResponse createItem(User user, ItemRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.ITEMS, "add");

        Item item = Item.builder()
                .name(request.getName())
                .category(request.getCategory())
                .sizeDescription(request.getSizeDescription())
                .build();
        item = itemRepository.save(item);
        return mapToItemResponse(item);
    }

    @Transactional
    public ItemResponse updateItem(User user, Long itemId, ItemRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.ITEMS, "edit");
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));
        item.setName(request.getName());
        item.setCategory(request.getCategory());
        item.setSizeDescription(request.getSizeDescription());
        item = itemRepository.save(item);
        return mapToItemResponse(item);
    }

    @Transactional
    public void deleteItem(User user, Long itemId) {
        permissionService.checkPermission(user, UserPermission.ResourceType.ITEMS, "delete");
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));
        itemRepository.delete(item);
    }

    // Company-specific item pricing
    public List<CompanyItemResponse> getCompanyItems(User user) {
        permissionService.checkPermission(user, UserPermission.ResourceType.ITEMS, "show");
        return companyItemRepository.findByCompanyId(user.getCompany().getId()).stream()
                .map(this::mapToCompanyItemResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CompanyItemResponse addCompanyItem(User user, CompanyItemRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.ITEMS, "add");

        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        if (companyItemRepository.existsByCompanyIdAndItemId(user.getCompany().getId(), request.getItemId())) {
            throw new BadRequestException("This item already has pricing for your company");
        }

        CompanyItem companyItem = CompanyItem.builder()
                .company(user.getCompany())
                .item(item)
                .clientCost(request.getClientCost())
                .subcontractorCost(request.getSubcontractorCost())
                .build();
        companyItem = companyItemRepository.save(companyItem);
        return mapToCompanyItemResponse(companyItem);
    }

    @Transactional
    public CompanyItemResponse updateCompanyItem(User user, Long companyItemId, CompanyItemRequest request) {
        permissionService.checkPermission(user, UserPermission.ResourceType.ITEMS, "edit");
        CompanyItem ci = companyItemRepository.findById(companyItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Company item not found"));
        if (!ci.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Company item not found");
        }
        ci.setClientCost(request.getClientCost());
        ci.setSubcontractorCost(request.getSubcontractorCost());
        ci = companyItemRepository.save(ci);
        return mapToCompanyItemResponse(ci);
    }

    @Transactional
    public void deleteCompanyItem(User user, Long companyItemId) {
        permissionService.checkPermission(user, UserPermission.ResourceType.ITEMS, "delete");
        CompanyItem ci = companyItemRepository.findById(companyItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Company item not found"));
        if (!ci.getCompany().getId().equals(user.getCompany().getId())) {
            throw new ResourceNotFoundException("Company item not found");
        }
        companyItemRepository.delete(ci);
    }

    private ItemResponse mapToItemResponse(Item item) {
        return ItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .category(item.getCategory())
                .sizeDescription(item.getSizeDescription())
                .build();
    }

    private CompanyItemResponse mapToCompanyItemResponse(CompanyItem ci) {
        return CompanyItemResponse.builder()
                .id(ci.getId())
                .itemId(ci.getItem().getId())
                .itemName(ci.getItem().getName())
                .category(ci.getItem().getCategory())
                .sizeDescription(ci.getItem().getSizeDescription())
                .clientCost(ci.getClientCost())
                .subcontractorCost(ci.getSubcontractorCost())
                .build();
    }
}
