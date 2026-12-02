package com.dietcare.web;

import java.io.IOException;
import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dietcare.domain.DietPlan;
import com.dietcare.domain.DoctorProfile;
import com.dietcare.domain.PatientProfile;
import com.dietcare.domain.UserAccount;
import com.dietcare.service.DietComparison;
import com.dietcare.service.DietService;
import com.dietcare.service.ProfileService;
import com.dietcare.service.ProgressService;
import com.dietcare.service.UserService;
import com.dietcare.web.dto.PatientProfileForm;

@Controller
@RequestMapping("/patient")
public class PatientController {

    private final UserService users;
    private final DietService diets;
    private final ProfileService profiles;
    private final ProgressService progress;

    public PatientController(UserService users,
                             DietService diets,
                             ProfileService profiles,
                             ProgressService progress) {
        this.users = users;
        this.diets = diets;
        this.profiles = profiles;
        this.progress = progress;
    }

    @GetMapping
    public String dashboard(Principal principal, Model model) {
        UserAccount patient = users.requireByPublicId(principal.getName());
        PatientProfile patientProfile = profiles.getPatientProfile(patient);
        DoctorProfile doctorProfile = patient.getDoctor() == null ? null : profiles.getDoctorProfile(patient.getDoctor());

        DietPlan current = diets.currentPlan(patient);
        DietPlan previous = diets.previousPlan(patient, current);
        ProgressService.PatientProgressSummary pSummary = progress.getProgressSummary(patient);

        model.addAttribute("patient", patient);
        model.addAttribute("patientProfile", patientProfile);
        model.addAttribute("doctorProfile", doctorProfile);
        model.addAttribute("current", current);
        model.addAttribute("previous", previous);
        model.addAttribute("comparison", current == null ? null : DietComparison.compare(previous, current));
        model.addAttribute("adherence", diets.adherence(current));
        model.addAttribute("todayLog", diets.todayLog(current));
        model.addAttribute("logs", diets.logsForPatient(patient));
        model.addAttribute("summary", pSummary);
        model.addAttribute("mealSlots", diets.mealSlots(current));

        return "patient/dashboard";
    }

    @PostMapping("/log")
    public String logDay(Principal principal,
                         @RequestParam boolean followed,
                         @RequestParam(required = false) String comment,
                         @RequestParam(required = false) Double weight,
                         @RequestParam(required = false) Double waterIntake,
                         RedirectAttributes redirectAttributes) {
        UserAccount patient = users.requireByPublicId(principal.getName());
        try {
            diets.logDay(patient, followed, comment, weight, waterIntake);
            redirectAttributes.addFlashAttribute("message",
                    followed ? "Great job! Recorded as YES (Followed today's diet)." : "Recorded as NO (Missed today's diet). Keep going!");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/patient";
    }

    @GetMapping("/diet-info")
    public String dietInfo(Principal principal, Model model) {
        UserAccount patient = users.requireByPublicId(principal.getName());
        DietPlan current = diets.currentPlan(patient);
        DoctorProfile doctorProfile = patient.getDoctor() == null ? null : profiles.getDoctorProfile(patient.getDoctor());

        model.addAttribute("patient", patient);
        model.addAttribute("current", current);
        model.addAttribute("doctorProfile", doctorProfile);
        model.addAttribute("mealSlots", diets.mealSlots(current));
        return "patient/diet-info";
    }

    @GetMapping("/profile")
    public String profileForm(Principal principal, Model model) {
        UserAccount patient = users.requireByPublicId(principal.getName());
        PatientProfile profile = profiles.getPatientProfile(patient);

        PatientProfileForm form = new PatientProfileForm();
        form.setName(patient.getName());
        form.setAge(profile.getAge());
        form.setGender(profile.getGender());
        form.setHeightCm(profile.getHeightCm());
        form.setCurrentWeightKg(profile.getCurrentWeightKg());
        form.setGoalWeightKg(profile.getGoalWeightKg());
        form.setHealthGoals(profile.getHealthGoals());
        form.setMedicalConditions(profile.getMedicalConditions());

        model.addAttribute("patient", patient);
        model.addAttribute("profile", profile);
        model.addAttribute("form", form);
        model.addAttribute("current", diets.currentPlan(patient));
        model.addAttribute("doctorProfile", patient.getDoctor() == null ? null : profiles.getDoctorProfile(patient.getDoctor()));
        return "patient/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Principal principal,
                                @ModelAttribute("form") PatientProfileForm form,
                                RedirectAttributes redirectAttributes) {
        UserAccount patient = users.requireByPublicId(principal.getName());
        try {
            profiles.updatePatientProfile(patient, form);
            redirectAttributes.addFlashAttribute("message", "Profile updated successfully.");
        } catch (IOException ex) {
            redirectAttributes.addFlashAttribute("error", "Failed to upload picture: " + ex.getMessage());
        }
        return "redirect:/patient/profile";
    }
}
