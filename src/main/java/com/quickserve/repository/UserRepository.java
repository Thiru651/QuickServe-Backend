package com.quickserve.repository;

import com.quickserve.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByRoleName(String roleName);
    
    // Phase 4 additions
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    Optional<User> findByResetToken(String resetToken);
}
