package com.example.project_final.service;

import com.example.project_final.dto.AppointmentRequest;
import com.example.project_final.entity.Appointment;
import com.example.project_final.entity.AppointmentStatus;
import com.example.project_final.entity.Doctor;
import com.example.project_final.entity.User;
import com.example.project_final.repository.AppointmentRepository;
import com.example.project_final.repository.DoctorRepository;
import com.example.project_final.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    @Transactional
    public Appointment book(String patientUsername, AppointmentRequest request) {
        if (request.getAppointmentTime() == null
                || request.getAppointmentTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment time must be in the future");
        }

        if (appointmentRepository.existsByDoctorIdAndAppointmentTime(
                request.getDoctorId(), request.getAppointmentTime())) {
            throw new IllegalStateException("Doctor already has an appointment at this time");
        }

        User patient = userRepository.findByUsername(patientUsername)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + patientUsername));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found: " + request.getDoctorId()));

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentTime(request.getAppointmentTime())
                .status(AppointmentStatus.PENDING)
                .reason(request.getReason())
                .build();

        return appointmentRepository.save(appointment);
    }

    @Transactional
    public void cancel(Long appointmentId, String requesterUsername) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found: " + appointmentId));

        if (!appointment.getPatient().getUsername().equals(requesterUsername)) {
            throw new IllegalStateException("Only the booking patient can cancel this appointment");
        }
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Completed appointments cannot be cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
    }

    @Transactional(readOnly = true)
    public List<Appointment> getByPatient(String patientUsername) {
        User patient = userRepository.findByUsername(patientUsername)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + patientUsername));
        return appointmentRepository.findByPatientIdOrderByAppointmentTimeDesc(patient.getId());
    }
}
