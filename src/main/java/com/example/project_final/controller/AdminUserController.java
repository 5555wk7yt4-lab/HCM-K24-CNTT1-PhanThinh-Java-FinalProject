package com.example.project_final.controller;

import com.example.project_final.entity.Doctor;
import com.example.project_final.entity.Role;
import com.example.project_final.entity.User;
import com.example.project_final.entity.UserProfile;
import com.example.project_final.service.UserService;
import com.example.project_final.repository.DoctorRepository;
import com.example.project_final.repository.SpecialtyRepository;
import com.example.project_final.repository.UserProfileRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorRepository doctorRepository;
    private final UserProfileRepository userProfileRepository;

    @GetMapping
    public String list(Model model) {
        try {
            model.addAttribute("users", userService.getAll());
        } catch (Exception e) {
            log.error("Error fetching users", e);
            model.addAttribute("error", "Error loading users");
        }
        return "admin/users_list";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        try {
            User user = userService.getById(id);
            UserProfile profile = userService.getProfileByUserId(id);
            Optional<Doctor> doctor = doctorRepository.findByUserId(id);

            model.addAttribute("user", user);
            model.addAttribute("profile", profile != null ? profile : new UserProfile());
            model.addAttribute("specialties", specialtyRepository.findAll());
            model.addAttribute("doctor", doctor.orElse(null));
            return "admin/users_form";
        } catch (EntityNotFoundException ex) {
            log.warn("User not found: {}", id);
            return "redirect:/admin/users?error=notfound";
        } catch (Exception e) {
            log.error("Error editing user: {}", id, e);
            return "redirect:/admin/users?error=server";
        }
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(required = false) String role,
                         @RequestParam(required = false) Boolean enabled,
                         @RequestParam(required = false) String fullName,
                         @RequestParam(required = false) String phone,
                         @RequestParam(required = false) Long specialtyId,
                         Model model) {
        try {
            User user = userService.getById(id);
            Role oldRole = user.getRole();

            if (enabled != null) {
                user.setEnabled(enabled);
            }

            if (role != null && !role.isEmpty()) {
                Role newRole = Role.valueOf(role);
                user.setRole(newRole);

                if (newRole == Role.DOCTOR && oldRole != Role.DOCTOR) {
                    if (doctorRepository.findByUserId(id).isEmpty()) {
                        var specialties = specialtyRepository.findAll();
                        if (specialties.isEmpty()) {
                            throw new EntityNotFoundException("No specialties found");
                        }

                        var specialty = specialtyId != null && specialtyId > 0
                            ? specialtyRepository.findById(specialtyId).orElse(specialties.get(0))
                            : specialties.get(0);

                        Doctor newDoctor = Doctor.builder()
                                .user(user)
                                .specialty(specialty)
                                .experienceYears(0)
                                .build();
                        doctorRepository.save(newDoctor);
                        log.info("Created doctor record for user: {}", id);
                    }
                }
            }

            userService.updateDirectly(user);

            if (fullName != null || phone != null) {
                UserProfile profile = userProfileRepository.findByUserId(id).orElse(null);
                if (profile == null) {
                    profile = UserProfile.builder()
                            .user(user)
                            .fullName(fullName != null ? fullName : "")
                            .phone(phone != null ? phone : "")
                            .build();
                } else {
                    if (fullName != null && !fullName.isEmpty()) profile.setFullName(fullName);
                    if (phone != null && !phone.isEmpty()) profile.setPhone(phone);
                }
                userProfileRepository.save(profile);
            }

            log.info("Updated user: {}", id);
            return "redirect:/admin/users?success=updated";
        } catch (EntityNotFoundException ex) {
            log.warn("Entity not found: {}", ex.getMessage());
            return "redirect:/admin/users?error=notfound";
        } catch (Exception e) {
            log.error("Error updating user: {}", id, e);
            return "redirect:/admin/users?error=server";
        }
    }

    @PostMapping("/change-role/{id}")
    public String changeRole(@PathVariable Long id, @RequestParam String newRole) {
        try {
            User user = userService.getById(id);
            Role oldRole = user.getRole();
            Role targetRole = Role.valueOf(newRole.toUpperCase());
            user.setRole(targetRole);

            if (targetRole == Role.DOCTOR && oldRole != Role.DOCTOR) {
                if (doctorRepository.findByUserId(id).isEmpty()) {
                    var specialties = specialtyRepository.findAll();
                    if (specialties.isEmpty()) {
                        throw new EntityNotFoundException("No specialties found");
                    }

                    Doctor doctor = Doctor.builder()
                            .user(user)
                            .specialty(specialties.get(0))
                            .experienceYears(0)
                            .build();
                    doctorRepository.save(doctor);
                }
            }

            userService.updateDirectly(user);
            log.info("Changed role for user {} to {}", id, targetRole);
            return "redirect:/admin/users?success=rolechanged";
        } catch (Exception e) {
            log.error("Error changing role: {}", id, e);
            return "redirect:/admin/users?error=server";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        try {
            userService.delete(id);
            return "redirect:/admin/users?success=deleted";
        } catch (Exception e) {
            log.error("Error deleting user: {}", id, e);
            return "redirect:/admin/users?error=server";
        }
    }
}
