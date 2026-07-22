package com.quickserve.service;

import com.quickserve.dto.ServiceItemDto;
import java.util.List;

public interface ServiceItemService {
    List<ServiceItemDto> getAllActiveServices();
    List<ServiceItemDto> getServicesByCategory(Long categoryId);
    ServiceItemDto getServiceById(Long id);
    ServiceItemDto createService(ServiceItemDto serviceItemDto);
    List<ServiceItemDto> searchServices(String keyword);
}
