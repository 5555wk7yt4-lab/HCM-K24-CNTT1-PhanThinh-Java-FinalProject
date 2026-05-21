package com.example.project_final.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopDoctorResponse {

    private Long doctorId;
    private String doctorName;
    private String specialty;
    private Long appointmentCount;
}

