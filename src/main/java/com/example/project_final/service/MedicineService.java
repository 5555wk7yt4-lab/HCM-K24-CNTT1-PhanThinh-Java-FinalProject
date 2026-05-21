package com.example.project_final.service;

import com.example.project_final.entity.Medicine;
import com.example.project_final.repository.MedicineRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private final MedicineRepository medicineRepository;

    @Transactional(readOnly = true)
    public List<Medicine> getAll() {
        return medicineRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Medicine getById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Medicine not found: " + id));
    }

    @Transactional
    public Medicine create(Medicine medicine) {
        medicine.setId(null);
        return medicineRepository.save(medicine);
    }

    @Transactional
    public Medicine update(Long id, Medicine source) {
        Medicine target = getById(id);
        target.setName(source.getName());
        target.setDescription(source.getDescription());
        target.setUnit(source.getUnit());
        target.setPrice(source.getPrice());
        target.setStockQuantity(source.getStockQuantity());
        target.setManufacturer(source.getManufacturer());
        return target;
    }

    @Transactional
    public void delete(Long id) {
        if (!medicineRepository.existsById(id)) {
            throw new EntityNotFoundException("Medicine not found: " + id);
        }
        medicineRepository.deleteById(id);
    }

    @Transactional
    public void updateStock(Long medicineId, Integer quantity) {
        Medicine medicine = getById(medicineId);
        int newStock = medicine.getStockQuantity() - quantity;
        if (newStock < 0) {
            throw new IllegalArgumentException("Insufficient stock for medicine: " + medicine.getName());
        }
        medicine.setStockQuantity(newStock);
        medicineRepository.save(medicine);
    }
}
