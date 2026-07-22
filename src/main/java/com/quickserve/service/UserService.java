package com.quickserve.service;

import com.quickserve.dto.UserDto;
import java.util.List;

public interface UserService {
    UserDto getUserById(Long id);
    List<UserDto> getUsersByRole(String roleName);
    void updateAvailabilityStatus(Long userId, String status);
}
