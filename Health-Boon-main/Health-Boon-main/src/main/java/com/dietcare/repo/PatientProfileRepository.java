package com.dietcare.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dietcare.domain.PatientProfile;
import com.dietcare.domain.UserAccount;

public interface PatientProfileRepository extends JpaRepository<PatientProfile, Long> {

    Optional<PatientProfile> findByUser(UserAccount user);
}
