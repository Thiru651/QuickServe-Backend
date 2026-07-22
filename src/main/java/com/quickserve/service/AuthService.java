package com.quickserve.service;

import com.quickserve.dto.*;

public interface AuthService {
    UserDto registerCustomer(RegisterDto registerDto);
    UserDto registerProvider(RegisterDto registerDto);
    UserDto login(LoginDto loginDto);
    void changePassword(Long userId, ChangePasswordDto changePasswordDto);
    void forgotPassword(ForgotPasswordDto forgotPasswordDto);
    void resetPassword(ResetPasswordDto resetPasswordDto);
}
