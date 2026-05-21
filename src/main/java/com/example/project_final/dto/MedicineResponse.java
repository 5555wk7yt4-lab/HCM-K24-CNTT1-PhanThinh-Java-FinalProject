package com.example.project_final.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicineResponse {

    private Long id;
    private String name;
    private String description;
    private String unit;
    private BigDecimal price;
    private Integer stockQuantity;
    private String manufacturer;
    private LocalDateTime createdAt;
}

