package com.quickserve.controller;

import com.quickserve.dto.*;
import com.quickserve.exception.AuthenticationException;
import com.quickserve.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register/customer")
    public ResponseEntity<UserDto> registerCustomer(@Valid @RequestBody RegisterDto dto) {
        return new ResponseEntity<>(authService.registerCustomer(dto), HttpStatus.CREATED);
    }

    @PostMapping("/register/provider")
    public ResponseEntity<UserDto> registerProvider(@Valid @RequestBody RegisterDto dto) {
        return new ResponseEntity<>(authService.registerProvider(dto), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@Valid @RequestBody LoginDto dto, HttpServletRequest request) {
        UserDto user = authService.login(dto);
        
        // Manage session
        HttpSession session = request.getSession(true);
        session.setAttribute("userId", user.getId());
        session.setAttribute("role", user.getRoleName());
        session.setAttribute("name", user.getFirstName() + " " + user.getLastName());
        session.setAttribute("createdAt", LocalDateTime.now());
        
        return ResponseEntity.ok(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.ok("Logged out successfully");
    }

    @GetMapping("/session")
    public ResponseEntity<SessionDto> getSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            throw new AuthenticationException("No active session");
        }
        
        SessionDto sessionDto = new SessionDto(
            (Long) session.getAttribute("userId"),
            (String) session.getAttribute("role"),
            (String) session.getAttribute("name"),
            (LocalDateTime) session.getAttribute("createdAt")
        );
        return ResponseEntity.ok(sessionDto);
    }

    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(@Valid @RequestBody ChangePasswordDto dto, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            throw new AuthenticationException("You must be logged in to change your password");
        }
        
        Long userId = (Long) session.getAttribute("userId");
        authService.changePassword(userId, dto);
        return ResponseEntity.ok("Password changed successfully");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@Valid @RequestBody ForgotPasswordDto dto) {
        authService.forgotPassword(dto);
        return ResponseEntity.ok("If the email exists, a password reset token has been sent.");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetPasswordDto dto) {
        authService.resetPassword(dto);
        return ResponseEntity.ok("Password reset successfully. You can now login.");
    }
}
