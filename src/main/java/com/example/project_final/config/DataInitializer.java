package com.example.project_final.config;

import com.example.project_final.entity.Role;
import com.example.project_final.entity.User;
import com.example.project_final.entity.UserProfile;
import com.example.project_final.entity.Doctor;
import com.example.project_final.entity.Specialty;
import com.example.project_final.entity.Medicine;
import com.example.project_final.repository.UserProfileRepository;
import com.example.project_final.repository.UserRepository;
import com.example.project_final.repository.DoctorRepository;
import com.example.project_final.repository.SpecialtyRepository;
import com.example.project_final.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Data initializer that ensures an admin account exists for testing.
 * It will create or update the account `ThinhPhanAdmin` with the password `Admin123@@`.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final SpecialtyRepository specialtyRepository;
    private final DoctorRepository doctorRepository;
    private final MedicineRepository medicineRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Initialize specialties
        initializeSpecialties();

        // Initialize medicines
        initializeMedicines();

        // Initialize admin account
        initializeAdmin();

        // Initialize sample doctors
        initializeSampleDoctors();
    }

    private void initializeSpecialties() {
        if (specialtyRepository.count() == 0) {
            specialtyRepository.saveAll(List.of(
                    Specialty.builder().name("Cardiology").description("Bác sĩ Tim mạch").build(),
                    Specialty.builder().name("Dermatology").description("Bác sĩ Da liễu").build(),
                    Specialty.builder().name("Neurology").description("Bác sĩ Thần kinh").build(),
                    Specialty.builder().name("Orthopedics").description("Bác sĩ Xương khớp").build(),
                    Specialty.builder().name("Pediatrics").description("Bác sĩ Nhi khoa").build()
            ));
            log.info("Created sample specialties");
        }
    }

    private void initializeMedicines() {
        if (medicineRepository.count() == 0) {
            medicineRepository.saveAll(List.of(
                    Medicine.builder()
                            .name("Paracetamol")
                            .description("Thuốc giảm đau hạ sốt")
                            .unit("Box")
                            .price(BigDecimal.valueOf(25000))
                            .stockQuantity(100)
                            .manufacturer("DHG Pharma")
                            .build(),
                    Medicine.builder()
                            .name("Amoxicillin")
                            .description("Kháng sinh")
                            .unit("Bottle")
                            .price(BigDecimal.valueOf(55000))
                            .stockQuantity(50)
                            .manufacturer("Imexpharm")
                            .build(),
                    Medicine.builder()
                            .name("Vitamin C")
                            .description("Tăng đề kháng")
                            .unit("Box")
                            .price(BigDecimal.valueOf(30000))
                            .stockQuantity(200)
                            .manufacturer("Traphaco")
                            .build(),
                    Medicine.builder()
                            .name("Aspirin")
                            .description("Thuốc chống viêm")
                            .unit("Box")
                            .price(BigDecimal.valueOf(15000))
                            .stockQuantity(150)
                            .manufacturer("Bayer")
                            .build(),
                    Medicine.builder()
                            .name("Ibuprofen")
                            .description("Thuốc giảm đau, hạ sốt")
                            .unit("Box")
                            .price(BigDecimal.valueOf(20000))
                            .stockQuantity(120)
                            .manufacturer("Abbott")
                            .build()
            ));
            log.info("Created sample medicines");
        }
    }

    private void initializeAdmin() {
        final String username = "ThinhPhanAdmin";
        final String rawPassword = "Admin123@@";

        userRepository.findByUsername(username).ifPresentOrElse(user -> {
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setRole(Role.ADMIN);
            user.setEnabled(true);
            userRepository.save(user);
            log.info("Updated existing admin user: {}", username);

            if (userProfileRepository.findByUserId(user.getId()).isEmpty()) {
                UserProfile profile = UserProfile.builder()
                        .user(user)
                        .fullName("Thinh Phan Admin")
                        .phone("0123456789")
                        .build();
                userProfileRepository.save(profile);
                log.info("Created profile for existing admin user: {}", username);
            }

        }, () -> {
            User user = User.builder()
                    .username(username)
                    .password(passwordEncoder.encode(rawPassword))
                    .role(Role.ADMIN)
                    .enabled(true)
                    .build();
            userRepository.save(user);

            UserProfile profile = UserProfile.builder()
                    .user(user)
                    .fullName("Thinh Phan Admin")
                    .phone("0123456789")
                    .build();
            userProfileRepository.save(profile);

            log.info("Created new admin user: {}", username);
        });
    }

    private void initializeSampleDoctors() {
        // Create sample doctor "Bacsi" if not exists
        String doctorUsername = "Bacsi";
        if (userRepository.findByUsername(doctorUsername).isEmpty()) {
            User doctor = User.builder()
                    .username(doctorUsername)
                    .password(passwordEncoder.encode("bacsi123@@"))
                    .role(Role.DOCTOR)
                    .enabled(true)
                    .build();
            userRepository.save(doctor);

            UserProfile profile = UserProfile.builder()
                    .user(doctor)
                    .fullName("Bác Sĩ Chuyên Khoa")
                    .phone("0987654321")
                    .build();
            userProfileRepository.save(profile);

            Specialty cardiology = specialtyRepository.findAll().stream()
                    .filter(s -> s.getName().equals("Cardiology"))
                    .findFirst()
                    .orElse(specialtyRepository.findAll().get(0));

            Doctor doctorRecord = Doctor.builder()
                    .user(doctor)
                    .specialty(cardiology)
                    .experienceYears(5)
                    .qualification("MD - Medical University")
                    .bio("Cardiology specialist")
                    .build();
            doctorRepository.save(doctorRecord);
            log.info("Created sample doctor: {}", doctorUsername);
        }

        // Create another doctor
        String doctorUsername2 = "doctor.tran";
        if (userRepository.findByUsername(doctorUsername2).isEmpty()) {
            User doctor2 = User.builder()
                    .username(doctorUsername2)
                    .password(passwordEncoder.encode("DoctorPass123@@"))
                    .role(Role.DOCTOR)
                    .enabled(true)
                    .build();
            userRepository.save(doctor2);

            UserProfile profile2 = UserProfile.builder()
                    .user(doctor2)
                    .fullName("Dr. Trần Thị B")
                    .phone("0912345678")
                    .build();
            userProfileRepository.save(profile2);

            Specialty dermatology = specialtyRepository.findAll().stream()
                    .filter(s -> s.getName().equals("Dermatology"))
                    .findFirst()
                    .orElse(specialtyRepository.findAll().get(1));

            Doctor doctorRecord2 = Doctor.builder()
                    .user(doctor2)
                    .specialty(dermatology)
                    .experienceYears(3)
                    .qualification("MD - Hanoi Medical")
                    .bio("Dermatology specialist")
                    .build();
            doctorRepository.save(doctorRecord2);
            log.info("Created sample doctor: {}", doctorUsername2);
        }

        // Create sample patient
        String patientUsername = "patient.hoang";
        if (userRepository.findByUsername(patientUsername).isEmpty()) {
            User patient = User.builder()
                    .username(patientUsername)
                    .password(passwordEncoder.encode("PatientPass123@@"))
                    .role(Role.PATIENT)
                    .enabled(true)
                    .build();
            userRepository.save(patient);

            UserProfile patientProfile = UserProfile.builder()
                    .user(patient)
                    .fullName("Hoàng Văn C")
                    .phone("0909123456")
                    .build();
            userProfileRepository.save(patientProfile);
            log.info("Created sample patient: {}", patientUsername);
        }
    }
}


