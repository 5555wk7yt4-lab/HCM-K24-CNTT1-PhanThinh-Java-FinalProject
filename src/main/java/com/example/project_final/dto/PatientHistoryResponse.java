package com.example.project_final.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientHistoryResponse {

    private Long appointmentId;
    private String doctorName;
    private String doctorSpecialty;
    private String diagnosis;
    private LocalDateTime appointmentDate;
    private String appointmentStatus;
    private List<MedicineDetailResponse> medicines;
}

