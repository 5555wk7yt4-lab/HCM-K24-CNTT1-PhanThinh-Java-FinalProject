package com.example.project_final.repository;

import com.example.project_final.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    @Query("SELECT p FROM Prescription p " +
            "JOIN p.medicalRecord mr " +
            "JOIN mr.appointment a " +
            "WHERE a.patient.id = :patientId")
    java.util.List<Prescription> findByPatientId(@Param("patientId") Long patientId);

    @Query("SELECT p FROM Prescription p WHERE p.medicalRecord.id = :medicalRecordId")
    Optional<Prescription> findByMedicalRecordId(@Param("medicalRecordId") Long medicalRecordId);
}
