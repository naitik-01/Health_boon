package com.dietcare.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dietcare.domain.DietLog;
import com.dietcare.domain.DietPlan;
import com.dietcare.domain.PatientProfile;
import com.dietcare.domain.Role;
import com.dietcare.domain.UserAccount;
import com.dietcare.repo.DietLogRepository;
import com.dietcare.repo.DietPlanRepository;
import com.dietcare.repo.PatientProfileRepository;
import com.dietcare.repo.UserAccountRepository;
import com.dietcare.web.dto.DietPlanForm;

@Service
public class DietService {

    private final DietPlanRepository plans;
    private final DietLogRepository logs;
    private final UserAccountRepository users;
    private final PatientProfileRepository patientProfiles;

    public DietService(DietPlanRepository plans,
                       DietLogRepository logs,
                       UserAccountRepository users,
                       PatientProfileRepository patientProfiles) {
        this.plans = plans;
        this.logs = logs;
        this.users = users;
        this.patientProfiles = patientProfiles;
    }

    public List<DietPlan> plansForPatient(UserAccount patient) {
        return plans.findByPatientOrderByStartDateDesc(patient);
    }

    public DietPlan currentPlan(UserAccount patient) {
        return plans.findFirstByPatientOrderByStartDateDesc(patient).orElse(null);
    }

    public DietPlan previousPlan(UserAccount patient, DietPlan current) {
        List<DietPlan> all = plans.findByPatientOrderByStartDateDesc(patient);
        if (current == null || all.size() < 2) {
            return null;
        }
        return all.stream()
                .filter(plan -> !plan.getId().equals(current.getId()))
                .findFirst()
                .orElse(null);
    }

    public DietPlan requirePlan(Long id) {
        return plans.findById(id).orElseThrow(() -> new IllegalArgumentException("Diet plan not found."));
    }

    public List<DietLog> logsFor(DietPlan plan) {
        return logs.findByDietPlanOrderByLogDateDesc(plan);
    }

    public List<DietLog> logsForPatient(UserAccount patient) {
        return logs.findByPatientOrderByLogDateDesc(patient);
    }

    public List<DietLog> filteredLogsFor(DietPlan plan, String dateQuery, Boolean statusFilter) {
        List<DietLog> all = plan == null ? List.of() : logsForPatient(plan.getPatient());
        return all.stream().filter(log -> {
            boolean matchesDate = true;
            if (dateQuery != null && !dateQuery.isBlank()) {
                matchesDate = log.getLogDate().toString().contains(dateQuery.trim());
            }
            boolean matchesStatus = true;
            if (statusFilter != null) {
                matchesStatus = (log.isFollowed() == statusFilter);
            }
            return matchesDate && matchesStatus;
        }).collect(Collectors.toList());
    }

    public DietLog todayLog(DietPlan plan) {
        if (plan == null) {
            return null;
        }
        return logs.findByDietPlanAndLogDate(plan, LocalDate.now()).orElse(null);
    }

    public Adherence adherence(DietPlan plan) {
        if (plan == null) {
            return new Adherence(0, 0, 0);
        }
        long followed = logs.countByDietPlanAndFollowedTrue(plan);
        long logged = logs.countByDietPlan(plan);
        int percent = logged == 0 ? 0 : (int) Math.round((followed * 100.0) / logged);
        return new Adherence(followed, logged, percent);
    }

    public DietPlanForm toForm(DietPlan plan) {
        DietPlanForm form = new DietPlanForm();
        if (plan == null) {
            form.setWaterTargetLitres(3.0);
            form.setBreakfastTime("08:00");
            form.setLunchTime("13:00");
            form.setDinnerTime("20:00");
            form.setSnackTime("17:00");
            return form;
        }
        form.setId(plan.getId());
        form.setPatientId(plan.getPatient().getId());
        form.setStartDate(plan.getStartDate());
        form.setEndDate(plan.getEndDate());
        form.setTitle(plan.getTitle());
        form.setBreakfast(plan.getBreakfast());
        form.setBreakfastTime(plan.getBreakfastTime());
        form.setBreakfastQuantity(plan.getBreakfastQuantity());
        form.setBreakfastCalories(plan.getBreakfastCalories());
        form.setLunch(plan.getLunch());
        form.setLunchTime(plan.getLunchTime());
        form.setLunchQuantity(plan.getLunchQuantity());
        form.setLunchCalories(plan.getLunchCalories());
        form.setDinner(plan.getDinner());
        form.setDinnerTime(plan.getDinnerTime());
        form.setDinnerQuantity(plan.getDinnerQuantity());
        form.setDinnerCalories(plan.getDinnerCalories());
        form.setSnacks(plan.getSnacks());
        form.setSnackTime(plan.getSnackTime());
        form.setSnackQuantity(plan.getSnackQuantity());
        form.setSnackCalories(plan.getSnackCalories());
        form.setRestrictions(plan.getRestrictions());
        form.setFoodsToAvoid(plan.getFoodsToAvoid());
        form.setWaterTargetLitres(plan.getWaterTargetLitres() == null ? 3.0 : plan.getWaterTargetLitres());
        form.setDailyCalories(plan.getDailyCalories());
        form.setNotes(plan.getNotes());
        return form;
    }

    @Transactional
    public DietPlan assignPlan(UserAccount doctor, DietPlanForm form) {
        UserAccount patient = requireAssignedPatient(doctor, form.getPatientId());
        DietPlan plan;
        if (form.getId() != null) {
            plan = requirePlan(form.getId());
            if (!plan.getDoctor().getId().equals(doctor.getId())
                    || !plan.getPatient().getId().equals(patient.getId())) {
                throw new IllegalArgumentException("You can only edit diet plans for your assigned patients.");
            }
        } else {
            plan = new DietPlan();
            plan.setDoctor(doctor);
            plan.setPatient(patient);
        }
        applyForm(plan, form);
        return plans.save(plan);
    }

    @Transactional
    public void logDay(UserAccount patient, boolean followed, String comment, Double weight, Double waterIntake) {
        DietPlan plan = currentPlan(patient);
        if (plan == null) {
            throw new IllegalArgumentException("No diet plan has been assigned yet.");
        }
        persistLog(patient, plan, LocalDate.now(), followed, comment, weight, waterIntake);
    }

    @Transactional
    public void logDayForDate(UserAccount patient, DietPlan plan, LocalDate date, boolean followed, String comment, Double weight) {
        persistLog(patient, plan, date, followed, comment, weight, null);
    }

    public List<MealSlot> mealSlots(DietPlan plan) {
        if (plan == null) {
            return List.of();
        }
        List<MealSlot> slots = new ArrayList<>();
        slots.add(new MealSlot("Breakfast", plan.getBreakfastTime(), plan.getBreakfast(),
                plan.getBreakfastQuantity(), plan.getBreakfastCalories()));
        slots.add(new MealSlot("Lunch", plan.getLunchTime(), plan.getLunch(),
                plan.getLunchQuantity(), plan.getLunchCalories()));
        slots.add(new MealSlot("Snacks", plan.getSnackTime(), plan.getSnacks(),
                plan.getSnackQuantity(), plan.getSnackCalories()));
        slots.add(new MealSlot("Dinner", plan.getDinnerTime(), plan.getDinner(),
                plan.getDinnerQuantity(), plan.getDinnerCalories()));
        return slots;
    }

    public String dietDaySummary(DietPlan plan) {
        if (plan == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(plan.getTitle());
        for (MealSlot slot : mealSlots(plan)) {
            if (slot.food() == null || slot.food().isBlank()) {
                continue;
            }
            sb.append(" | ").append(slot.name()).append(": ").append(slot.food());
            if (slot.quantity() != null && !slot.quantity().isBlank()) {
                sb.append(" (").append(slot.quantity()).append(")");
            }
            if (slot.calories() != null) {
                sb.append(" ").append(slot.calories()).append(" kcal");
            }
        }
        return sb.toString();
    }

    private void persistLog(UserAccount patient, DietPlan plan, LocalDate date, boolean followed,
                            String comment, Double weight, Double waterIntake) {
        DietLog log = logs.findByDietPlanAndLogDate(plan, date).orElseGet(DietLog::new);
        boolean isNew = log.getId() == null;
        if (!isNew && !log.getLogDate().equals(date)) {
            throw new IllegalStateException("Cannot overwrite a different day's diet record.");
        }
        log.setDietPlan(plan);
        log.setPatient(patient);
        log.setDoctor(plan.getDoctor());
        log.setLogDate(date);
        log.setFollowed(followed);
        log.setComment(blankToNull(comment));
        log.setDietDaySummary(dietDaySummary(plan));
        if (weight != null) {
            log.setWeightOnDate(weight);
            PatientProfile profile = patientProfiles.findByUser(patient).orElseGet(() -> {
                PatientProfile created = new PatientProfile();
                created.setUser(patient);
                return created;
            });
            profile.setCurrentWeightKg(weight);
            patientProfiles.save(profile);
        }
        if (waterIntake != null) {
            log.setWaterIntakeLitres(waterIntake);
        }
        log.setUpdatedAt(LocalDateTime.now());
        logs.save(log);
    }

    private UserAccount requireAssignedPatient(UserAccount doctor, Long patientId) {
        UserAccount patient = users.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found."));
        if (patient.getRole() != Role.PATIENT || patient.getDoctor() == null
                || !patient.getDoctor().getId().equals(doctor.getId())) {
            throw new IllegalArgumentException("This patient is not assigned to you.");
        }
        return patient;
    }

    private void applyForm(DietPlan plan, DietPlanForm form) {
        plan.setStartDate(form.getStartDate());
        if (form.getEndDate() != null) {
            if (form.getEndDate().isBefore(form.getStartDate())) {
                throw new IllegalArgumentException("End date cannot be before start date.");
            }
            plan.setEndDate(form.getEndDate());
        } else {
            plan.setEndDate(form.getStartDate().plusDays(DietPlan.DURATION_DAYS - 1));
        }
        plan.setTitle(form.getTitle().trim());
        plan.setBreakfast(form.getBreakfast().trim());
        plan.setBreakfastTime(blankToNull(form.getBreakfastTime()));
        plan.setBreakfastQuantity(blankToNull(form.getBreakfastQuantity()));
        plan.setBreakfastCalories(form.getBreakfastCalories());
        plan.setLunch(form.getLunch().trim());
        plan.setLunchTime(blankToNull(form.getLunchTime()));
        plan.setLunchQuantity(blankToNull(form.getLunchQuantity()));
        plan.setLunchCalories(form.getLunchCalories());
        plan.setDinner(form.getDinner().trim());
        plan.setDinnerTime(blankToNull(form.getDinnerTime()));
        plan.setDinnerQuantity(blankToNull(form.getDinnerQuantity()));
        plan.setDinnerCalories(form.getDinnerCalories());
        plan.setSnacks(blankToNull(form.getSnacks()));
        plan.setSnackTime(blankToNull(form.getSnackTime()));
        plan.setSnackQuantity(blankToNull(form.getSnackQuantity()));
        plan.setSnackCalories(form.getSnackCalories());
        plan.setRestrictions(blankToNull(form.getRestrictions()));
        plan.setFoodsToAvoid(blankToNull(form.getFoodsToAvoid()));
        plan.setWaterTargetLitres(form.getWaterTargetLitres());
        plan.setDailyCalories(form.getDailyCalories());
        plan.setNotes(blankToNull(form.getNotes()));
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public record MealSlot(String name, String time, String food, String quantity, Integer calories) {}

    public record Adherence(long followedDays, long loggedDays, int percent) {
        public long expectedDays() {
            return loggedDays;
        }

        public String statusLabel() {
            if (loggedDays == 0) {
                return "Not started";
            }
            if (percent >= 80) {
                return "Following well";
            }
            if (percent >= 50) {
                return "Partially following";
            }
            return "Not following";
        }
    }
}
