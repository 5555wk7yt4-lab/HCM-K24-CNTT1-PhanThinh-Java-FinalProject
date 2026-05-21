package com.example.project_final.controller;

import com.example.project_final.dto.PatientHistoryResponse;
import com.example.project_final.entity.Gender;
import com.example.project_final.entity.User;
import com.example.project_final.entity.UserProfile;
import com.example.project_final.repository.UserProfileRepository;
import com.example.project_final.repository.UserRepository;
import com.example.project_final.service.PatientHistoryService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientHistoryService patientHistoryService;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    @GetMapping("/history")
    public String getHistory(Authentication authentication, Model model) {
        String username = authentication.getName();
        List<PatientHistoryResponse> history = patientHistoryService.getPatientHistoryByUsername(username);
        model.addAttribute("histories", history);
        return "patient/history";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("title", "Patient Dashboard");
        return "patient/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        User user = currentUser(authentication);
        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> UserProfile.builder().user(user).fullName(user.getUsername()).build());
        model.addAttribute("user", user);
        model.addAttribute("profile", profile);
        model.addAttribute("genders", Gender.values());
        return "patient/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication,
                                @RequestParam String fullName,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String address,
                                @RequestParam(required = false) Gender gender,
                                @RequestParam(required = false)
                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateOfBirth) {
        User user = currentUser(authentication);
        UserProfile profile = userProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> UserProfile.builder().user(user).build());
        profile.setFullName(fullName);
        profile.setPhone(phone);
        profile.setAddress(address);
        profile.setGender(gender);
        profile.setDateOfBirth(dateOfBirth);
        userProfileRepository.save(profile);
        return "redirect:/patient/profile?success";
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found: " + authentication.getName()));
    }
}

