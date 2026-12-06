package com.example.logsanalyzer.repository;

import com.example.logsanalyzer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.logsanalyzer.entity.UserRole;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    
    Optional<User> findById(Long id);

    long countByRole(UserRole role);
}