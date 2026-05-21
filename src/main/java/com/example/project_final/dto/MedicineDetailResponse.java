package com.example.project_final.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicineDetailResponse {

    private Long medicineId;
    private String medicineName;
    private Integer quantity;
    private String dosage;
    private String instruction;
    private BigDecimal price;
}

