package com.example.project_final.controller;

import com.example.project_final.dto.MedicalRecordRequest;
import com.example.project_final.entity.AppointmentStatus;
import com.example.project_final.entity.Doctor;
import com.example.project_final.entity.Gender;
import com.example.project_final.entity.User;
import com.example.project_final.entity.UserProfile;
import com.example.project_final.repository.AppointmentRepository;
import com.example.project_final.repository.DoctorRepository;
import com.example.project_final.repository.MedicineRepository;
import com.example.project_final.repository.SpecialtyRepository;
import com.example.project_final.repository.UserProfileRepository;
import com.example.project_final.repository.UserRepository;
import com.example.project_final.service.MedicalRecordService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorController {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final SpecialtyRepository specialtyRepository;
    private final MedicineRepository medicineRepository;
    private final MedicalRecordService medicalRecordService;

    @GetMapping("/appointments")
    public String pendingPatients(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Doctor doctor = currentDoctor(userDetails);
        model.addAttribute("appointments", appointmentRepository
                .findByDoctorIdAndStatusInOrderByAppointmentTimeAsc(
                        doctor.getId(),
                        List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED)));
        return "doctor/appointments/list";
    }

    @GetMapping("/examine/{appointmentId}")
    public String examineForm(@PathVariable Long appointmentId, Model model) {
        if (!model.containsAttribute("medicalRecordRequest")) {
            MedicalRecordRequest request = new MedicalRecordRequest();
            request.setAppointmentId(appointmentId);
            model.addAttribute("medicalRecordRequest", request);
        }
        model.addAttribute("appointment", appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found: " + appointmentId)));
        model.addAttribute("medicines", medicineRepository.findAll());
        return "doctor/examine/form";
    }

    @PostMapping("/examine")
    public String submitExamination(
            @Valid @ModelAttribute("medicalRecordRequest") MedicalRecordRequest request,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("medicines", medicineRepository.findAll());
            return "doctor/examine/form";
        }

        try {
            medicalRecordService.examine(request);
        } catch (IllegalStateException | EntityNotFoundException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("medicines", medicineRepository.findAll());
            return "doctor/examine/form";
        }

        return "redirect:/doctor/appointments";
    }

    private Doctor currentDoctor(UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found: " + userDetails.getUsername()));
        return doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Doctor profile not found for user: " + user.getUsername()));
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Doctor doctor = currentDoctor(userDetails);
        long upcomingCount = appointmentRepository
                .findByDoctorIdAndStatusInOrderByAppointmentTimeAsc(
                        doctor.getId(),
                        List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED))
                .size();
        model.addAttribute("upcomingAppointments", upcomingCount);
        model.addAttribute("title", "Doctor Dashboard");
        return "doctor/dashboard";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = currentUser(userDetails);
        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Doctor profile not found for user: " + user.getUsername()));
        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> UserProfile.builder().user(user).fullName(user.getUsername()).build());

        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        model.addAttribute("doctor", doctor);
        model.addAttribute("genders", Gender.values());
        model.addAttribute("specialties", specialtyRepository.findAll());
        return "doctor/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam String fullName,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String address,
                                @RequestParam(required = false) Gender gender,
                                @RequestParam(required = false)
                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfBirth,
                                @RequestParam(required = false) Long specialtyId,
                                @RequestParam(required = false) Integer experienceYears,
                                @RequestParam(required = false) String qualification,
                                @RequestParam(required = false) String bio) {
        User user = currentUser(userDetails);
        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> UserProfile.builder().user(user).build());
        profile.setFullName(fullName);
        profile.setPhone(phone);
        profile.setAddress(address);
        profile.setGender(gender);
        profile.setDateOfBirth(dateOfBirth);
        userProfileRepository.save(profile);

        Doctor doctor = doctorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Doctor profile not found for user: " + user.getUsername()));
        if (specialtyId != null) {
            doctor.setSpecialty(specialtyRepository.findById(specialtyId)
                    .orElseThrow(() -> new EntityNotFoundException("Specialty not found: " + specialtyId)));
        }
        doctor.setExperienceYears(experienceYears);
        doctor.setQualification(qualification);
        doctor.setBio(bio);
        doctorRepository.save(doctor);

        return "redirect:/doctor/profile?success";
    }

    private User currentUser(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found: " + userDetails.getUsername()));
    }
}
