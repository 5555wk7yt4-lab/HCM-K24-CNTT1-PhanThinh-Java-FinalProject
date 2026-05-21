package com.example.project_final.service;

import com.example.project_final.dto.MedicineDetailResponse;
import com.example.project_final.dto.PatientHistoryResponse;
import com.example.project_final.entity.Appointment;
import com.example.project_final.entity.MedicalRecord;
import com.example.project_final.entity.Prescription;
import com.example.project_final.entity.PrescriptionDetail;
import com.example.project_final.entity.User;
import com.example.project_final.repository.AppointmentRepository;
import com.example.project_final.repository.MedicalRecordRepository;
import com.example.project_final.repository.PrescriptionRepository;
import com.example.project_final.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientHistoryService {

    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<PatientHistoryResponse> getPatientHistoryByUsername(String username) {
        User patient = userRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found: " + username));
        return getPatientHistoryById(patient.getId());
    }

    @Transactional(readOnly = true)
    public List<PatientHistoryResponse> getPatientHistoryById(Long patientId) {
        // Get all appointments with medical records for this patient
        List<Appointment> appointments = appointmentRepository.findByPatientIdOrderByAppointmentTimeDesc(patientId);

        List<PatientHistoryResponse> histories = new ArrayList<>();

        for (Appointment appointment : appointments) {
            // Get medical record
            List<MedicalRecord> records = medicalRecordRepository.findByPatientId(patientId);

            for (MedicalRecord record : records) {
                if (record.getAppointment().getId().equals(appointment.getId())) {
                    // Get prescription and details
                    Optional<Prescription> prescriptionOpt = prescriptionRepository.findByMedicalRecordId(record.getId());

                    List<MedicineDetailResponse> medicines = new ArrayList<>();
                    if (prescriptionOpt.isPresent()) {
                        Prescription prescription = prescriptionOpt.get();
                        medicines = prescription.getDetails().stream()
                                .map(this::convertToMedicineDetailResponse)
                                .collect(Collectors.toList());
                    }

                    // Build response
                    PatientHistoryResponse history = PatientHistoryResponse.builder()
                            .appointmentId(appointment.getId())
                            .doctorName(appointment.getDoctor().getUser().getUsername())
                            .doctorSpecialty(appointment.getDoctor().getSpecialty().getName())
                            .diagnosis(record.getDiagnosis())
                            .appointmentDate(appointment.getAppointmentTime())
                            .appointmentStatus(appointment.getStatus().toString())
                            .medicines(medicines)
                            .build();

                    histories.add(history);
                }
            }
        }

        return histories;
    }

    private MedicineDetailResponse convertToMedicineDetailResponse(PrescriptionDetail detail) {
        return MedicineDetailResponse.builder()
                .medicineId(detail.getMedicine().getId())
                .medicineName(detail.getMedicine().getName())
                .quantity(detail.getQuantity())
                .dosage(detail.getDosage())
                .instruction(detail.getInstruction())
                .price(detail.getMedicine().getPrice())
                .build();
    }
}

