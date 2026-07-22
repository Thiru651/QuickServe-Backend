package com.quickserve.service.impl;

import com.quickserve.dto.UserDto;
import com.quickserve.entity.User;
import com.quickserve.repository.UserRepository;
import com.quickserve.service.UserService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user);
    }

    @Override
    public List<UserDto> getUsersByRole(String roleName) {
        return userRepository.findByRoleName(roleName).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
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

    @Override
    public void updateAvailabilityStatus(Long userId, String status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setAvailabilityStatus(status);
        userRepository.save(user);
    }
}
