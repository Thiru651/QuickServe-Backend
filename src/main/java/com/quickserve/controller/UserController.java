package com.quickserve.controller;

import com.quickserve.dto.UserDto;
import com.quickserve.entity.Role;
import com.quickserve.entity.User;
import com.quickserve.repository.RoleRepository;
import com.quickserve.repository.UserRepository;
import com.quickserve.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserController(UserService userService, UserRepository userRepository, RoleRepository roleRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/providers")
    public ResponseEntity<List<UserDto>> getAllProviders() {
        Role providerRole = roleRepository.findByName("ROLE_PROVIDER").orElse(null);
        if (providerRole == null) return ResponseEntity.ok(List.of());
        
        return ResponseEntity.ok(userRepository.findAll().stream()
            .filter(u -> u.getRole().getId().equals(providerRole.getId()) && u.getIsActive() && "AVAILABLE".equals(u.getAvailabilityStatus()))
            .map(this::mapToDto)
            .collect(Collectors.toList()));
    }

    @GetMapping("/providers/category/{categoryId}")
    public ResponseEntity<List<UserDto>> getProvidersByCategory(@PathVariable Long categoryId) {
        Role providerRole = roleRepository.findByName("ROLE_PROVIDER").orElse(null);
        if (providerRole == null) return ResponseEntity.ok(List.of());

        return ResponseEntity.ok(userRepository.findAll().stream()
            .filter(u -> u.getRole().getId().equals(providerRole.getId()) && u.getIsActive() && "AVAILABLE".equals(u.getAvailabilityStatus()))
            .filter(u -> u.getCategory() != null && u.getCategory().getId().equals(categoryId))
            .map(this::mapToDto)
            .collect(Collectors.toList()));
    }

    private UserDto mapToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setPhone(user.getPhone());
        dto.setRoleName(user.getRole() != null ? user.getRole().getName() : null);
        dto.setProfilePhotoUrl(user.getProfilePhotoUrl());
        if (user.getCategory() != null) {
            dto.setCategoryId(user.getCategory().getId());
            dto.setCategoryName(user.getCategory().getName());
        }
        
        dto.setExperience(user.getExperience());
        dto.setLocation(user.getLocation());
        dto.setRating(user.getRating());
        dto.setAvailabilityStatus(user.getAvailabilityStatus());
        dto.setBasePrice(user.getBasePrice());

        return dto;
    }

    @GetMapping("/role/{roleName}")
    public ResponseEntity<List<UserDto>> getUsersByRole(@PathVariable String roleName) {
        return ResponseEntity.ok(userService.getUsersByRole(roleName));
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<Void> updateAvailabilityStatus(@PathVariable Long id, @RequestParam String status) {
        userService.updateAvailabilityStatus(id, status);
        return ResponseEntity.ok().build();
    }
}
