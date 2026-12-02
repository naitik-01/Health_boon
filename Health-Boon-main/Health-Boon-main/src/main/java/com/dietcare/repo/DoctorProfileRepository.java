package com.dietcare.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dietcare.domain.DoctorProfile;
import com.dietcare.domain.UserAccount;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {

    Optional<DoctorProfile> findByUser(UserAccount user);
}
