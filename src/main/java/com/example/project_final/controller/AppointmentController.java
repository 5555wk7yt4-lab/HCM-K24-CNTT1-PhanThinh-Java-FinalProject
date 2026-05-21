package com.example.project_final.controller;

import com.example.project_final.dto.AppointmentRequest;
import com.example.project_final.repository.DoctorRepository;
import com.example.project_final.repository.SpecialtyRepository;
import com.example.project_final.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/patient/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorRepository doctorRepository;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("appointments", appointmentService.getByPatient(userDetails.getUsername()));
        return "patient/appointments/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("appointmentRequest")) {
            model.addAttribute("appointmentRequest", new AppointmentRequest());
        }
        model.addAttribute("specialties", specialtyRepository.findAll());
        model.addAttribute("doctors", doctorRepository.findAll());
        return "patient/appointments/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("appointmentRequest") AppointmentRequest request,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal UserDetails userDetails,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("specialties", specialtyRepository.findAll());
            model.addAttribute("doctors", doctorRepository.findAll());
            return "patient/appointments/form";
        }

        try {
            appointmentService.book(userDetails.getUsername(), request);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("specialties", specialtyRepository.findAll());
            model.addAttribute("doctors", doctorRepository.findAll());
            return "patient/appointments/form";
        }

        return "redirect:/patient/appointments";
    }

    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails) {
        appointmentService.cancel(id, userDetails.getUsername());
        return "redirect:/patient/appointments";
    }
}
