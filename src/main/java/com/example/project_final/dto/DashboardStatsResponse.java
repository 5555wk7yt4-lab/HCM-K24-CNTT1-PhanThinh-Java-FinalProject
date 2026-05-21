package com.example.project_final.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsResponse {

    private Long totalAppointments;
    private Long completedAppointments;
    private Long cancelledAppointments;
    private Long totalPatients;
    private Long totalDoctors;
    private Long totalMedicines;
    private Map<String, Long> appointmentsByMonth;
    private List<TopDoctorResponse> topDoctors;
}

