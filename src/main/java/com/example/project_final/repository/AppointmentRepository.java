package com.example.project_final.repository;

import com.example.project_final.entity.Appointment;
import com.example.project_final.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByDoctorIdAndAppointmentTime(Long doctorId, LocalDateTime appointmentTime);

    List<Appointment> findByPatientIdOrderByAppointmentTimeDesc(Long patientId);

    List<Appointment> findByDoctorIdOrderByAppointmentTimeAsc(Long doctorId);

    List<Appointment> findByDoctorIdAndStatusInOrderByAppointmentTimeAsc(
            Long doctorId, Collection<AppointmentStatus> statuses);

    @Query(value = "SELECT COUNT(*) FROM appointments WHERE status = 'COMPLETED'", nativeQuery = true)
    Long countCompletedAppointments();

    @Query(value = "SELECT COUNT(*) FROM appointments WHERE status = 'CANCELLED'", nativeQuery = true)
    Long countCancelledAppointments();

    @Query(value = "SELECT COUNT(*) FROM appointments", nativeQuery = true)
    Long countTotalAppointments();

    @Query(value = "SELECT DATE_FORMAT(a.appointment_time, '%Y-%m') AS month, COUNT(*) AS count " +
            "FROM appointments a " +
            "WHERE YEAR(a.appointment_time) = YEAR(CURDATE()) " +
            "GROUP BY DATE_FORMAT(a.appointment_time, '%Y-%m')", nativeQuery = true)
    List<Object[]> getAppointmentsByMonth();

    @Query(value = "SELECT d.id, u.username, s.name, COUNT(a.id) AS appointment_count " +
            "FROM doctors d " +
            "JOIN users u ON d.user_id = u.id " +
            "JOIN specialties s ON d.specialty_id = s.id " +
            "LEFT JOIN appointments a ON d.id = a.doctor_id " +
            "GROUP BY d.id, u.username, s.name " +
            "ORDER BY appointment_count DESC " +
            "LIMIT 5", nativeQuery = true)
    List<Object[]> getTopDoctorsByAppointments();
}
