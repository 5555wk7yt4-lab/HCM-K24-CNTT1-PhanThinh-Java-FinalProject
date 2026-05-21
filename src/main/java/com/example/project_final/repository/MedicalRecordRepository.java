package com.example.project_final.repository;

import com.example.project_final.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

    @Query("SELECT mr FROM MedicalRecord mr " +
            "JOIN mr.appointment a " +
            "WHERE a.patient.id = :patientId " +
            "ORDER BY a.appointmentTime DESC")
    List<MedicalRecord> findByPatientId(@Param("patientId") Long patientId);
}
