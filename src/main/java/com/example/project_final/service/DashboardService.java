package com.example.project_final.service;

import com.example.project_final.dto.DashboardStatsResponse;
import com.example.project_final.dto.TopDoctorResponse;
import com.example.project_final.repository.AppointmentRepository;
import com.example.project_final.repository.DoctorRepository;
import com.example.project_final.repository.MedicineRepository;
import com.example.project_final.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        Long totalAppointments = appointmentRepository.countTotalAppointments();
        Long completedAppointments = appointmentRepository.countCompletedAppointments();
        Long cancelledAppointments = appointmentRepository.countCancelledAppointments();
        Long totalPatients = userRepository.countPatients();
        Long totalDoctors = doctorRepository.countTotalDoctors();
        Long totalMedicines = medicineRepository.countTotalMedicines();

        Map<String, Long> appointmentsByMonth = getAppointmentsByMonth();
        List<TopDoctorResponse> topDoctors = getTopDoctors();

        return DashboardStatsResponse.builder()
                .totalAppointments(totalAppointments)
                .completedAppointments(completedAppointments)
                .cancelledAppointments(cancelledAppointments)
                .totalPatients(totalPatients)
                .totalDoctors(totalDoctors)
                .totalMedicines(totalMedicines)
                .appointmentsByMonth(appointmentsByMonth)
                .topDoctors(topDoctors)
                .build();
    }

    @Transactional(readOnly = true)
    private Map<String, Long> getAppointmentsByMonth() {
        List<Object[]> results = appointmentRepository.getAppointmentsByMonth();
        Map<String, Long> map = new HashMap<>();

        for (Object[] row : results) {
            String month = (String) row[0];
            Long count = ((Number) row[1]).longValue();
            map.put(month, count);
        }

        return map;
    }

    @Transactional(readOnly = true)
    private List<TopDoctorResponse> getTopDoctors() {
        List<Object[]> results = appointmentRepository.getTopDoctorsByAppointments();
        List<TopDoctorResponse> topDoctors = new ArrayList<>();

        for (Object[] row : results) {
            Long doctorId = ((Number) row[0]).longValue();
            String doctorName = (String) row[1];
            String specialty = (String) row[2];
            Long appointmentCount = ((Number) row[3]).longValue();

            TopDoctorResponse response = TopDoctorResponse.builder()
                    .doctorId(doctorId)
                    .doctorName(doctorName)
                    .specialty(specialty)
                    .appointmentCount(appointmentCount)
                    .build();

            topDoctors.add(response);
        }

        return topDoctors;
    }
}

