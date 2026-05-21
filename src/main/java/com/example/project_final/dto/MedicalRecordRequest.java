package com.example.project_final.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalRecordRequest {

    @NotNull(message = "Appointment is required")
    private Long appointmentId;

    private String symptoms;

    private String diagnosis;

    private String note;

    @Valid
    @Builder.Default
    private List<PrescriptionItemRequest> items = new ArrayList<>();
}
