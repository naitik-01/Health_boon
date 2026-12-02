package com.dietcare.web;

import java.io.IOException;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dietcare.domain.DietLog;
import com.dietcare.domain.DietPlan;
import com.dietcare.domain.DoctorProfile;
import com.dietcare.domain.PatientProfile;
import com.dietcare.domain.UserAccount;
import com.dietcare.service.DietComparison;
import com.dietcare.service.DietService;
import com.dietcare.service.ExcelExportService;
import com.dietcare.service.ProfileService;
import com.dietcare.service.ProgressService;
import com.dietcare.service.UserService;
import com.dietcare.web.dto.DietPlanForm;
import com.dietcare.web.dto.DoctorProfileForm;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/doctor")
public class DoctorController {

    private final UserService users;
    private final DietService diets;
    private final ProfileService profiles;
    private final ProgressService progress;
    private final ExcelExportService excelExport;

    public DoctorController(UserService users,
                            DietService diets,
                            ProfileService profiles,
                            ProgressService progress,
                            ExcelExportService excelExport) {
        this.users = users;
        this.diets = diets;
        this.profiles = profiles;
        this.progress = progress;
        this.excelExport = excelExport;
    }

    @GetMapping
    public String dashboard(Principal principal, Model model) {
        UserAccount doctor = users.requireByPublicId(principal.getName());
        DoctorProfile doctorProfile = profiles.getDoctorProfile(doctor);
        List<UserAccount> patients = users.patientsOf(doctor);

        Map<Long, DietService.Adherence> adherenceMap = new LinkedHashMap<>();
        Map<Long, DietPlan> currentPlans = new LinkedHashMap<>();
        Map<Long, DietLog> todayLogs = new LinkedHashMap<>();
        Map<Long, ProgressService.PatientProgressSummary> progressMap = new LinkedHashMap<>();

        long todayFollowedCount = 0;
        long todayMissedCount = 0;
        long totalUpdatesToday = 0;
        List<ProgressService.PatientProgressSummary> summaries = new java.util.ArrayList<>();

        for (UserAccount patient : patients) {
            DietPlan current = diets.currentPlan(patient);
            currentPlans.put(patient.getId(), current);
            adherenceMap.put(patient.getId(), diets.adherence(current));

            DietLog tLog = diets.todayLog(current);
            todayLogs.put(patient.getId(), tLog);
            if (tLog != null) {
                totalUpdatesToday++;
                if (tLog.isFollowed()) todayFollowedCount++;
                else todayMissedCount++;
            }

            ProgressService.PatientProgressSummary pSummary = progress.getProgressSummary(patient);
            progressMap.put(patient.getId(), pSummary);
            summaries.add(pSummary);
        }

        model.addAttribute("doctor", doctor);
        model.addAttribute("doctorProfile", doctorProfile);
        model.addAttribute("patients", patients);
        model.addAttribute("adherence", adherenceMap);
        model.addAttribute("currentPlans", currentPlans);
        model.addAttribute("todayLogs", todayLogs);
        model.addAttribute("progressMap", progressMap);

        model.addAttribute("totalPatients", patients.size());
        model.addAttribute("totalUpdatesToday", totalUpdatesToday);
        model.addAttribute("todayFollowedCount", todayFollowedCount);
        model.addAttribute("todayMissedCount", todayMissedCount);
        model.addAttribute("overallAdherence", progress.clinicOverallAdherence(summaries));
        model.addAttribute("clinicMonthly", progress.clinicMonthlyBreakdown(doctor));

        return "doctor/dashboard";
    }

    @GetMapping("/profile")
    public String profileForm(Principal principal, Model model) {
        UserAccount doctor = users.requireByPublicId(principal.getName());
        DoctorProfile profile = profiles.getDoctorProfile(doctor);

        DoctorProfileForm form = new DoctorProfileForm();
        form.setName(doctor.getName());
        form.setContactNumber(doctor.getContactNumber());
        form.setAbout(profile.getAbout());
        form.setSpecialization(profile.getSpecialization());
        form.setExperienceYears(profile.getExperienceYears());
        form.setClinicInfo(profile.getClinicInfo());
        form.setDegrees(profile.getDegrees());
        form.setCertifications(profile.getCertifications());
        form.setQualifications(profile.getQualifications());

        model.addAttribute("doctor", doctor);
        model.addAttribute("profile", profile);
        model.addAttribute("form", form);
        return "doctor/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Principal principal,
                                @ModelAttribute("form") DoctorProfileForm form,
                                RedirectAttributes redirectAttributes) {
        UserAccount doctor = users.requireByPublicId(principal.getName());
        try {
            profiles.updateDoctorProfile(doctor, form);
            redirectAttributes.addFlashAttribute("message", "Doctor profile updated successfully.");
        } catch (IOException ex) {
            redirectAttributes.addFlashAttribute("error", "Failed to upload files: " + ex.getMessage());
        }
        return "redirect:/doctor/profile";
    }

    @GetMapping("/patients/{id}")
    public String patientDetail(@PathVariable Long id,
                                @RequestParam(required = false) String date,
                                @RequestParam(required = false) Boolean status,
                                Principal principal,
                                Model model) {
        UserAccount doctor = users.requireByPublicId(principal.getName());
        UserAccount patient = users.requireAssignedPatient(doctor, id);

        DietPlan current = diets.currentPlan(patient);
        DietPlan previous = diets.previousPlan(patient, current);
        PatientProfile patientProfile = profiles.getPatientProfile(patient);
        ProgressService.PatientProgressSummary pSummary = progress.getProgressSummary(patient);

        List<DietLog> filteredLogs = diets.filteredLogsFor(current, date, status);

        model.addAttribute("doctor", doctor);
        model.addAttribute("patient", patient);
        model.addAttribute("patientProfile", patientProfile);
        model.addAttribute("current", current);
        model.addAttribute("previous", previous);
        model.addAttribute("comparison", current == null ? null : DietComparison.compare(previous, current));
        model.addAttribute("adherence", diets.adherence(current));
        model.addAttribute("todayLog", diets.todayLog(current));
        model.addAttribute("logs", filteredLogs);
        model.addAttribute("summary", pSummary);
        model.addAttribute("history", diets.plansForPatient(patient));
        model.addAttribute("mealSlots", diets.mealSlots(current));
        model.addAttribute("filterDate", date);
        model.addAttribute("filterStatus", status);

        return "doctor/patient";
    }

    @GetMapping("/patients/{id}/diet")
    public String newDiet(@PathVariable Long id,
                          @RequestParam(name = "new", required = false, defaultValue = "false") boolean newPlan,
                          Principal principal,
                          Model model) {
        UserAccount doctor = users.requireByPublicId(principal.getName());
        UserAccount patient = users.requireAssignedPatient(doctor, id);
        DietPlan current = diets.currentPlan(patient);
        DietPlanForm form;
        boolean editing;
        if (newPlan || current == null) {
            form = diets.toForm(current);
            form.setId(null);
            form.setPatientId(patient.getId());
            form.setTitle(current == null ? "First diet plan" : "Updated diet plan");
            form.setStartDate(java.time.LocalDate.now());
            form.setEndDate(null);
            editing = false;
        } else {
            form = diets.toForm(current);
            editing = true;
        }
        model.addAttribute("doctor", doctor);
        model.addAttribute("patient", patient);
        model.addAttribute("previous", current);
        model.addAttribute("editing", editing);
        model.addAttribute("form", form);
        return "doctor/diet-form";
    }

    @PostMapping("/diets")
    public String saveDiet(Principal principal,
                           @Valid @ModelAttribute("form") DietPlanForm form,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        UserAccount doctor = users.requireByPublicId(principal.getName());
        UserAccount patient = users.requireAssignedPatient(doctor, form.getPatientId());
        if (bindingResult.hasErrors()) {
            model.addAttribute("doctor", doctor);
            model.addAttribute("patient", patient);
            model.addAttribute("previous", diets.currentPlan(patient));
            model.addAttribute("editing", form.getId() != null);
            return "doctor/diet-form";
        }
        DietPlan saved = diets.assignPlan(doctor, form);
        redirectAttributes.addFlashAttribute("message",
                form.getId() != null ? "Diet plan updated." : "Diet plan saved and assigned.");
        return "redirect:/doctor/patients/" + saved.getPatient().getId();
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestParam(required = false) Long patientId, Principal principal) throws IOException {
        UserAccount doctor = users.requireByPublicId(principal.getName());
        byte[] excelBytes;
        String fileName;

        if (patientId != null) {
            UserAccount patient = users.requireAssignedPatient(doctor, patientId);
            excelBytes = excelExport.exportPatientReport(doctor, patient);
            fileName = "DietCare_" + patient.getPublicId() + "_Report.xlsx";
        } else {
            excelBytes = excelExport.exportAllPatientsReport(doctor);
            fileName = "DietCare_All_Patients_Report.xlsx";
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excelBytes);
    }

}
