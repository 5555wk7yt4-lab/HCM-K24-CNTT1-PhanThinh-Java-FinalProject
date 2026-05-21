package com.example.project_final.repository;

import com.example.project_final.entity.Role;
import com.example.project_final.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("SELECT COUNT(*) FROM User WHERE role = com.example.project_final.entity.Role.PATIENT")
    Long countPatients();
}
