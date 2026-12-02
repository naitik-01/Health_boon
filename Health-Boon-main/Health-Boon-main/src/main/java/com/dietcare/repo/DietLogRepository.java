package com.dietcare.repo;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dietcare.domain.DietLog;
import com.dietcare.domain.DietPlan;
import com.dietcare.domain.UserAccount;

public interface DietLogRepository extends JpaRepository<DietLog, Long> {

    List<DietLog> findByDietPlanOrderByLogDateDesc(DietPlan dietPlan);

    List<DietLog> findByPatientOrderByLogDateDesc(UserAccount patient);

    Optional<DietLog> findByDietPlanAndLogDate(DietPlan dietPlan, LocalDate logDate);

    long countByDietPlanAndFollowedTrue(DietPlan dietPlan);

    long countByDietPlan(DietPlan dietPlan);
}
