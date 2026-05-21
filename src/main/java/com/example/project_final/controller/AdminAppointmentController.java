package com.example.project_final.controller;

import com.example.project_final.entity.Appointment;
import com.example.project_final.entity.AppointmentStatus;
import com.example.project_final.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/appointments")
@RequiredArgsConstructor
public class AdminAppointmentController {

    private final AppointmentRepository appointmentRepository;

    @GetMapping
    public String list(Model model) {
        List<Appointment> appointments = appointmentRepository.findAll();
        model.addAttribute("appointments", appointments);
        return "admin/appointments_list";
    }

    @PostMapping("/confirm/{id}")
    public String confirm(@PathVariable Long id) {
        Appointment appt = appointmentRepository.findById(id).orElse(null);
        if (appt != null) {
            appt.setStatus(AppointmentStatus.CONFIRMED);
            appointmentRepository.save(appt);
        }
        return "redirect:/admin/appointments";
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id) {
        Appointment appt = appointmentRepository.findById(id).orElse(null);
        if (appt != null) {
            appt.setStatus(AppointmentStatus.CANCELLED);
            appointmentRepository.save(appt);
        }
        return "redirect:/admin/appointments";
    }

    @PostMapping("/complete/{id}")
    public String complete(@PathVariable Long id) {
        Appointment appt = appointmentRepository.findById(id).orElse(null);
        if (appt != null) {
            appt.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepository.save(appt);
        }
        return "redirect:/admin/appointments";
    }
}

