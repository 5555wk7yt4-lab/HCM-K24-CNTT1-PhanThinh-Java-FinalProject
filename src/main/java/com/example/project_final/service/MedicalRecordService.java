package com.example.project_final.service;

import com.example.project_final.dto.MedicalRecordRequest;
import com.example.project_final.dto.PrescriptionItemRequest;
import com.example.project_final.entity.Appointment;
import com.example.project_final.entity.AppointmentStatus;
import com.example.project_final.entity.MedicalRecord;
import com.example.project_final.entity.Medicine;
import com.example.project_final.entity.Prescription;
import com.example.project_final.entity.PrescriptionDetail;
import com.example.project_final.entity.PrescriptionStatus;
import com.example.project_final.repository.AppointmentRepository;
import com.example.project_final.repository.MedicalRecordRepository;
import com.example.project_final.repository.MedicineRepository;
import com.example.project_final.repository.PrescriptionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public MedicalRecord examine(MedicalRecordRequest request) {
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Appointment not found: " + request.getAppointmentId()));

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Appointment has already been completed");
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot examine a cancelled appointment");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);

        MedicalRecord record = MedicalRecord.builder()
                .appointment(appointment)
                .symptoms(request.getSymptoms())
                .diagnosis(request.getDiagnosis())
                .note(request.getNote())
                .build();
        medicalRecordRepository.save(record);

        Prescription prescription = Prescription.builder()
                .medicalRecord(record)
                .status(PrescriptionStatus.PENDING)
                .build();
        prescriptionRepository.save(prescription);

        for (PrescriptionItemRequest item : request.getItems()) {
            Medicine medicine = medicineRepository.findById(item.getMedicineId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Medicine not found: " + item.getMedicineId()));

            PrescriptionDetail detail = PrescriptionDetail.builder()
                    .prescription(prescription)
                    .medicine(medicine)
                    .quantity(item.getQuantity())
                    .dosage(item.getDosage())
                    .instruction(item.getInstruction())
                    .build();
            entityManager.persist(detail);
        }

        return record;
    }
}
