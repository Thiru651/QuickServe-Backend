package com.quickserve.service.impl;

import com.quickserve.dto.*;
import com.quickserve.entity.Role;
import com.quickserve.entity.User;
import com.quickserve.exception.*;
import com.quickserve.repository.RoleRepository;
import com.quickserve.repository.RoleRepository;
import com.quickserve.repository.UserRepository;
import com.quickserve.repository.CategoryRepository;
import com.quickserve.service.AuthService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository, RoleRepository roleRepository, CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public UserDto registerCustomer(RegisterDto dto) {
        return registerUser(dto, "ROLE_CUSTOMER", true);
    }

    @Override
    public UserDto registerProvider(RegisterDto dto) {
        // Automatically approve providers as requested by user
        return registerUser(dto, "ROLE_PROVIDER", true);
    }

    private UserDto registerUser(RegisterDto dto, String roleName, boolean isActive) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new AuthenticationException("Passwords do not match");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new AuthenticationException("Email already registered");
        }
        if (userRepository.existsByPhone(dto.getPhone())) {
            throw new AuthenticationException("Phone number already registered");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName)));

        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(role);
        user.setIsActive(isActive);
        user.setProfilePhotoUrl(dto.getProfilePhotoUrl());

        if (dto.getCategoryId() != null) {
            com.quickserve.entity.Category cat = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
            user.setCategory(cat);
        }

        // Set provider specific fields
        if ("ROLE_PROVIDER".equals(roleName)) {
            user.setExperience(dto.getExperience());
            user.setLocation(dto.getLocation());
            user.setBasePrice(dto.getBasePrice());
            user.setRating(5.0); // Default rating for new providers
            user.setAvailabilityStatus("AVAILABLE");
        }

        User saved = userRepository.save(user);
        return mapToDto(saved);
    }

    @Override
    public UserDto login(LoginDto dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        // Check removed per user request so they don't have to verify by super admin
        // if (!user.getIsActive()) {
        //     throw new AccountInactiveException("Your account is currently inactive or blocked.");
        // }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        return mapToDto(user);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Incorrect old password");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new AuthenticationException("New passwords do not match");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public void forgotPassword(ForgotPasswordDto dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new UserNotFoundException("Email not found"));

        user.setResetToken(UUID.randomUUID().toString());
        user.setTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);
        
        // In a real app, send an email here with the token/link.
        System.out.println("DEBUG: Reset token for " + dto.getEmail() + " is " + user.getResetToken());
    }

    @Override
    public void resetPassword(ResetPasswordDto dto) {
        User user = userRepository.findByResetToken(dto.getToken())
                .orElseThrow(() -> new AuthenticationException("Invalid or expired reset token"));

        if (user.getTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new AuthenticationException("Reset token has expired");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new AuthenticationException("Passwords do not match");
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        user.setResetToken(null);
        user.setTokenExpiry(null);
        userRepository.save(user);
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
}
