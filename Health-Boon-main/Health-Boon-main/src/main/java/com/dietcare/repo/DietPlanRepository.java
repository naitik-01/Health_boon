package com.dietcare.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dietcare.domain.DietPlan;
import com.dietcare.domain.UserAccount;

public interface DietPlanRepository extends JpaRepository<DietPlan, Long> {

    List<DietPlan> findByPatientOrderByStartDateDesc(UserAccount patient);

    Optional<DietPlan> findFirstByPatientOrderByStartDateDesc(UserAccount patient);

    List<DietPlan> findByDoctorOrderByCreatedAtDesc(UserAccount doctor);
}
