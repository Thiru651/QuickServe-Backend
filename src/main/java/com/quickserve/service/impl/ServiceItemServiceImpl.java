package com.quickserve.service.impl;

import com.quickserve.dto.ServiceItemDto;
import com.quickserve.entity.Category;
import com.quickserve.entity.ServiceItem;
import com.quickserve.repository.CategoryRepository;
import com.quickserve.repository.ServiceItemRepository;
import com.quickserve.service.ServiceItemService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServiceItemServiceImpl implements ServiceItemService {

    private final ServiceItemRepository serviceItemRepository;
    private final CategoryRepository categoryRepository;

    public ServiceItemServiceImpl(ServiceItemRepository serviceItemRepository, CategoryRepository categoryRepository) {
        this.serviceItemRepository = serviceItemRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<ServiceItemDto> getAllActiveServices() {
        return serviceItemRepository.findAll().stream()
                .filter(ServiceItem::getIsActive)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ServiceItemDto> getServicesByCategory(Long categoryId) {
        return serviceItemRepository.findByCategoryIdAndIsActiveTrue(categoryId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ServiceItemDto getServiceById(Long id) {
        ServiceItem serviceItem = serviceItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service not found with id: " + id));
        return mapToDto(serviceItem);
    }

    @Override
    public ServiceItemDto createService(ServiceItemDto dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        ServiceItem serviceItem = new ServiceItem();
        serviceItem.setCategory(category);
        serviceItem.setName(dto.getName());
        serviceItem.setDescription(dto.getDescription());
        serviceItem.setBasePrice(dto.getBasePrice());
        serviceItem.setEstimatedDurationMins(dto.getEstimatedDurationMins());
        serviceItem.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        serviceItem.setImageUrl(dto.getImageUrl());

        ServiceItem saved = serviceItemRepository.save(serviceItem);
        return mapToDto(saved);
    }

    @Override
    public List<ServiceItemDto> searchServices(String keyword) {
        return serviceItemRepository.findAll().stream()
                .filter(ServiceItem::getIsActive)
                .filter(s -> s.getName().toLowerCase().contains(keyword.toLowerCase()) || 
                             s.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private ServiceItemDto mapToDto(ServiceItem entity) {
        return new ServiceItemDto(
                entity.getId(),
                entity.getCategory().getId(),
                entity.getCategory().getName(),
                entity.getName(),
                entity.getDescription(),
                entity.getBasePrice(),
                entity.getEstimatedDurationMins(),
                entity.getIsActive(),
                entity.getImageUrl()
        );
    }
}
