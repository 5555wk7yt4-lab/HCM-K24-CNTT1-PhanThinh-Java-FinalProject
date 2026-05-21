package com.example.project_final.service;

import com.example.project_final.entity.Medicine;
import com.example.project_final.entity.Prescription;
import com.example.project_final.entity.PrescriptionDetail;
import com.example.project_final.entity.PrescriptionStatus;
import com.example.project_final.repository.PrescriptionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;

    @Transactional
    public Prescription dispense(Long prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Prescription not found: " + prescriptionId));

        if (prescription.getStatus() == PrescriptionStatus.DISPENSED) {
            throw new IllegalStateException("Prescription has already been dispensed");
        }
        if (prescription.getStatus() == PrescriptionStatus.CANCELLED) {
            throw new IllegalStateException("Cannot dispense a cancelled prescription");
        }

        for (PrescriptionDetail detail : prescription.getDetails()) {
            Medicine medicine = detail.getMedicine();
            int required = detail.getQuantity();
            int available = medicine.getStockQuantity() == null ? 0 : medicine.getStockQuantity();
            if (available < required) {
                throw new IllegalStateException(
                        "Insufficient stock for medicine '" + medicine.getName()
                                + "' (required " + required + ", available " + available + ")");
            }
        }

        for (PrescriptionDetail detail : prescription.getDetails()) {
            Medicine medicine = detail.getMedicine();
            medicine.setStockQuantity(medicine.getStockQuantity() - detail.getQuantity());
        }

        prescription.setStatus(PrescriptionStatus.DISPENSED);
        return prescription;
    }
}
