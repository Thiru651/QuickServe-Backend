package com.quickserve.controller;

import com.quickserve.dto.ServiceItemDto;
import com.quickserve.service.ServiceItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class ServiceItemController {

    private final ServiceItemService serviceItemService;

    public ServiceItemController(ServiceItemService serviceItemService) {
        this.serviceItemService = serviceItemService;
    }

    @GetMapping
    public ResponseEntity<List<ServiceItemDto>> getAllServices() {
        return ResponseEntity.ok(serviceItemService.getAllActiveServices());
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ServiceItemDto>> getServicesByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(serviceItemService.getServicesByCategory(categoryId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceItemDto> getServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceItemService.getServiceById(id));
    }

    @PostMapping
    public ResponseEntity<ServiceItemDto> createService(@RequestBody ServiceItemDto dto) {
        return new ResponseEntity<>(serviceItemService.createService(dto), HttpStatus.CREATED);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ServiceItemDto>> searchServices(@RequestParam String keyword) {
        return ResponseEntity.ok(serviceItemService.searchServices(keyword));
    }
}
