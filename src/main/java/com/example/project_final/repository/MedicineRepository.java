package com.example.project_final.repository;

import com.example.project_final.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    @Query("SELECT COUNT(*) FROM Medicine")
    Long countTotalMedicines();
}
