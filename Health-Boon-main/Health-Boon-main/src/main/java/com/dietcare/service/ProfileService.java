package com.dietcare.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.dietcare.domain.DoctorProfile;
import com.dietcare.domain.PatientProfile;
import com.dietcare.domain.UserAccount;
import com.dietcare.repo.DoctorProfileRepository;
import com.dietcare.repo.PatientProfileRepository;
import com.dietcare.repo.UserAccountRepository;
import com.dietcare.web.dto.DoctorProfileForm;
import com.dietcare.web.dto.PatientProfileForm;

@Service
public class ProfileService {

    private static final String UPLOAD_DIR = "./uploads";

    private final DoctorProfileRepository doctorProfiles;
    private final PatientProfileRepository patientProfiles;
    private final UserAccountRepository users;

    public ProfileService(DoctorProfileRepository doctorProfiles,
                          PatientProfileRepository patientProfiles,
                          UserAccountRepository users) {
        this.doctorProfiles = doctorProfiles;
        this.patientProfiles = patientProfiles;
        this.users = users;
    }

    public DoctorProfile getDoctorProfile(UserAccount doctor) {
        return doctorProfiles.findByUser(doctor).orElseGet(() -> {
            DoctorProfile profile = new DoctorProfile();
            profile.setUser(doctor);
            return profile;
        });
    }

    public PatientProfile getPatientProfile(UserAccount patient) {
        return patientProfiles.findByUser(patient).orElseGet(() -> {
            PatientProfile profile = new PatientProfile();
            profile.setUser(patient);
            return profile;
        });
    }

    @Transactional
    public DoctorProfile updateDoctorProfile(UserAccount doctor, DoctorProfileForm form) throws IOException {
        if (form.getName() != null && !form.getName().isBlank()) {
            doctor.setName(form.getName().trim());
        }
        if (form.getContactNumber() != null && !form.getContactNumber().isBlank()) {
            doctor.setContactNumber(form.getContactNumber().trim());
        }
        users.save(doctor);

        DoctorProfile profile = getDoctorProfile(doctor);
        profile.setAbout(blankToNull(form.getAbout()));
        profile.setSpecialization(blankToNull(form.getSpecialization()));
        profile.setExperienceYears(form.getExperienceYears());
        profile.setClinicInfo(blankToNull(form.getClinicInfo()));
        profile.setDegrees(blankToNull(form.getDegrees()));
        profile.setCertifications(blankToNull(form.getCertifications()));
        profile.setQualifications(blankToNull(form.getQualifications()));

        if (form.getProfilePicture() != null && !form.getProfilePicture().isEmpty()) {
            String fileName = storeFile(form.getProfilePicture(), "doctor_photo_");
            profile.setProfilePicturePath("/uploads/" + fileName);
        }

        if (form.getCertificateFiles() != null && form.getCertificateFiles().length > 0) {
            List<String> certPaths = new ArrayList<>();
            if (profile.getCertificatePaths() != null && !profile.getCertificatePaths().isBlank()) {
                certPaths.addAll(Arrays.asList(profile.getCertificatePaths().split("\\|")));
            }
            for (MultipartFile file : form.getCertificateFiles()) {
                if (!file.isEmpty()) {
                    String storedName = storeFile(file, "cert_");
                    certPaths.add("/uploads/" + storedName);
                }
            }
            if (!certPaths.isEmpty()) {
                profile.setCertificatePaths(String.join("|", certPaths));
            }
        }

        return doctorProfiles.save(profile);
    }

    @Transactional
    public PatientProfile updatePatientProfile(UserAccount patient, PatientProfileForm form) throws IOException {
        if (form.getName() != null && !form.getName().isBlank()) {
            patient.setName(form.getName().trim());
            users.save(patient);
        }

        PatientProfile profile = getPatientProfile(patient);
        profile.setAge(form.getAge());
        profile.setGender(blankToNull(form.getGender()));
        profile.setHeightCm(form.getHeightCm());
        profile.setCurrentWeightKg(form.getCurrentWeightKg());
        profile.setGoalWeightKg(form.getGoalWeightKg());
        profile.setHealthGoals(blankToNull(form.getHealthGoals()));
        profile.setMedicalConditions(blankToNull(form.getMedicalConditions()));

        if (form.getProfilePicture() != null && !form.getProfilePicture().isEmpty()) {
            String fileName = storeFile(form.getProfilePicture(), "patient_photo_");
            profile.setProfilePicturePath("/uploads/" + fileName);
        }

        return patientProfiles.save(profile);
    }

    private String storeFile(MultipartFile file, String prefix) throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = prefix + UUID.randomUUID().toString().substring(0, 8) + extension;

        Path targetLocation = uploadPath.resolve(fileName);
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
        }
        return fileName;
    }

    private static String blankToNull(String str) {
        return (str == null || str.isBlank()) ? null : str.trim();
    }
}
