package com.example.project_final.repository;

import com.example.project_final.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByUserId(Long userId);

    List<Doctor> findBySpecialtyId(Long specialtyId);

    @Query("SELECT COUNT(*) FROM Doctor")
    Long countTotalDoctors();
}
