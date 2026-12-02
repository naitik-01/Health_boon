package com.dietcare.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dietcare.domain.Role;
import com.dietcare.domain.UserAccount;
import com.dietcare.repo.UserAccountRepository;
import com.dietcare.web.dto.RegisterForm;

@Service
public class UserService {

    private final UserAccountRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserAccountRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public UserAccount requireByPublicId(String publicId) {
        return users.findByPublicId(publicId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + publicId));
    }

    public List<UserAccount> patientsOf(UserAccount doctor) {
        return users.findByDoctorAndRoleOrderByNameAsc(doctor, Role.PATIENT);
    }

    public UserAccount requireAssignedPatient(UserAccount doctor, Long patientId) {
        UserAccount patient = users.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found."));
        if (patient.getRole() != Role.PATIENT || patient.getDoctor() == null
                || !patient.getDoctor().getId().equals(doctor.getId())) {
            throw new IllegalArgumentException("This patient is not assigned to you.");
        }
        return patient;
    }

    @Transactional
    public UserAccount register(RegisterForm form) {
        String publicId = form.getPublicId().trim().toUpperCase();
        if (users.existsByPublicId(publicId)) {
            throw new IllegalArgumentException("This ID is already registered.");
        }

        Role role = Role.valueOf(form.getRole());
        UserAccount account = new UserAccount();
        account.setPublicId(publicId);
        account.setName(form.getName().trim());
        account.setPassword(encoder.encode(form.getPassword()));
        account.setRole(role);

        if (role == Role.DOCTOR) {
            if (form.getContactNumber() == null || form.getContactNumber().isBlank()) {
                throw new IllegalArgumentException("Contact number is required for doctors.");
            }
            account.setContactNumber(form.getContactNumber().trim());
        } else {
            if (form.getDoctorPublicId() == null || form.getDoctorPublicId().isBlank()) {
                throw new IllegalArgumentException("Doctor ID is required so the patient can be linked.");
            }
            UserAccount doctor = users.findByPublicId(form.getDoctorPublicId().trim().toUpperCase())
                    .filter(user -> user.getRole() == Role.DOCTOR)
                    .orElseThrow(() -> new IllegalArgumentException("No doctor found with that ID."));
            account.setDoctor(doctor);
        }

        return users.save(account);
    }

    @Transactional
    public UserAccount createIfMissing(String publicId, String name, String rawPassword, Role role, String contact, UserAccount doctor) {
        return users.findByPublicId(publicId).orElseGet(() -> {
            UserAccount account = new UserAccount();
            account.setPublicId(publicId);
            account.setName(name);
            account.setPassword(encoder.encode(rawPassword));
            account.setRole(role);
            account.setContactNumber(contact);
            account.setDoctor(doctor);
            return users.save(account);
        });
    }
}
