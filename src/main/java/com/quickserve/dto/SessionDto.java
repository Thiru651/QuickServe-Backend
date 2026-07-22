package com.quickserve.dto;

import java.time.LocalDateTime;

public class SessionDto {
    private Long userId;
    private String role;
    private String name;
    private LocalDateTime sessionCreationTime;

    public SessionDto() {}

    public SessionDto(Long userId, String role, String name, LocalDateTime sessionCreationTime) {
        this.userId = userId;
        this.role = role;
        this.name = name;
        this.sessionCreationTime = sessionCreationTime;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public LocalDateTime getSessionCreationTime() { return sessionCreationTime; }
    public void setSessionCreationTime(LocalDateTime sessionCreationTime) { this.sessionCreationTime = sessionCreationTime; }
}
