package com.dietcare.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.dietcare.domain.DietPlan;
import com.dietcare.domain.DoctorProfile;
import com.dietcare.domain.PatientProfile;
import com.dietcare.domain.Role;
import com.dietcare.domain.UserAccount;
import com.dietcare.repo.DoctorProfileRepository;
import com.dietcare.repo.PatientProfileRepository;
import com.dietcare.service.DietService;
import com.dietcare.service.UserService;
import com.dietcare.web.dto.DietPlanForm;

@Component
public class DemoDataLoader implements CommandLineRunner {

    private final UserService users;
    private final DietService diets;
    private final DoctorProfileRepository doctorProfiles;
    private final PatientProfileRepository patientProfiles;

    public DemoDataLoader(UserService users,
                          DietService diets,
                          DoctorProfileRepository doctorProfiles,
                          PatientProfileRepository patientProfiles) {
        this.users = users;
        this.diets = diets;
        this.doctorProfiles = doctorProfiles;
        this.patientProfiles = patientProfiles;
    }

    @Override
    public void run(String... args) {
        UserAccount doctor = users.createIfMissing(
                "DOC1001",
                "Dr. Meera Sharma",
                "doctor123",
                Role.DOCTOR,
                "+91 9876543210",
                null);

        if (doctorProfiles.findByUser(doctor).isEmpty()) {
            DoctorProfile dp = new DoctorProfile();
            dp.setUser(doctor);
            dp.setSpecialization("Clinical Nutrition & Metabolic Health");
            dp.setExperienceYears(12);
            dp.setClinicInfo("Apollo Health Care & Diet Clinic, Sector 18, New Delhi");
            dp.setAbout("Experienced Senior Dietitian specializing in weight management, diabetic diet plans, and heart-healthy lifestyle interventions.");
            dp.setDegrees("B.Sc Nutrition & Dietetics, M.Sc Clinical Nutrition");
            dp.setCertifications("Certified Sports Nutritionist (ICMR), Diabetic Diet Specialist (IDA)");
            dp.setQualifications("Registered Dietitian, Clinical Nutrition Consultant");
            doctorProfiles.save(dp);
        }

        UserAccount patient1 = users.createIfMissing(
                "PAT2001",
                "Rahul Sharma",
                "patient123",
                Role.PATIENT,
                "+91 9811223344",
                doctor);

        if (patientProfiles.findByUser(patient1).isEmpty()) {
            PatientProfile pp1 = new PatientProfile();
            pp1.setUser(patient1);
            pp1.setAge(28);
            pp1.setGender("Male");
            pp1.setHeightCm(175.0);
            pp1.setCurrentWeightKg(72.0);
            pp1.setGoalWeightKg(68.0);
            pp1.setHealthGoals("Weight Loss, Muscle Tone & Stamina Enhancement");
            pp1.setMedicalConditions("Mild Hypertension, Borderline Cholesterol");
            patientProfiles.save(pp1);
        }

        UserAccount patient2 = users.createIfMissing(
                "PAT2002",
                "Priya Nambiar",
                "patient123",
                Role.PATIENT,
                "+91 9711556677",
                doctor);

        if (patientProfiles.findByUser(patient2).isEmpty()) {
            PatientProfile pp2 = new PatientProfile();
            pp2.setUser(patient2);
            pp2.setAge(32);
            pp2.setGender("Female");
            pp2.setHeightCm(162.0);
            pp2.setCurrentWeightKg(61.0);
            pp2.setGoalWeightKg(56.0);
            pp2.setHealthGoals("Post-pregnancy weight management & PCOS diet control");
            pp2.setMedicalConditions("PCOS");
            patientProfiles.save(pp2);
        }

        // Seed multi-month historical logs for Patient 1 (Rahul) to demonstrate Month 1, Month 2, Month 3, Month 4 comparisons!
        if (diets.currentPlan(patient1) == null) {
            LocalDate startDate = LocalDate.now().minusDays(105);

            DietPlanForm form1 = new DietPlanForm();
            form1.setPatientId(patient1.getId());
            form1.setStartDate(startDate);
            form1.setTitle("Phase 1: Weight Loss & Detox Diet");
            form1.setBreakfast("Oats porridge with almonds, chia seeds & 1 boiled egg");
            form1.setBreakfastTime("08:00");
            form1.setBreakfastQuantity("1 bowl + 1 egg");
            form1.setBreakfastCalories(380);
            form1.setLunch("2 Multigrain Rotis, Sprouts salad, Brown Rice, Dal & Boiled chicken/Paneer");
            form1.setLunchTime("13:00");
            form1.setLunchQuantity("2 rotis + 1 bowl dal + salad");
            form1.setLunchCalories(520);
            form1.setDinner("Grilled fish or Tofu, Sauteed veggies, Vegetable soup");
            form1.setDinnerTime("20:00");
            form1.setDinnerQuantity("1 serving + 1 bowl soup");
            form1.setDinnerCalories(420);
            form1.setSnacks("Green Tea & Roasted Makhana or Green Apple");
            form1.setSnackTime("17:00");
            form1.setSnackQuantity("1 cup tea + 1 handful makhana");
            form1.setSnackCalories(120);
            form1.setRestrictions("Strictly avoid refined sugar, deep fried foods, soda & alcohol");
            form1.setFoodsToAvoid("White bread, potato chips, sweets, commercial fruit juices");
            form1.setWaterTargetLitres(3.5);
            form1.setDailyCalories(1600);
            form1.setNotes("Drink 1 glass warm water with lemon every morning. Walk 30 mins after dinner.");
            DietPlan plan1 = diets.assignPlan(doctor, form1);

            // Month 1 logs (Days 1 - 30): 70% adherence (21 YES, 9 NO)
            double w1 = 78.0;
            for (int d = 105; d > 75; d--) {
                LocalDate dDate = LocalDate.now().minusDays(d);
                boolean followed = (d % 3 != 0); // ~70% followed
                String comment = followed ? "Followed all meals as prescribed" : "Missed evening snack due to work meeting";
                diets.logDayForDate(patient1, plan1, dDate, followed, comment, w1);
                w1 -= 0.1;
            }

            // Month 2 logs (Days 31 - 60): 78% adherence
            double w2 = 75.0;
            for (int d = 75; d > 45; d--) {
                LocalDate dDate = LocalDate.now().minusDays(d);
                boolean followed = (d % 4 != 0); // ~78% followed
                String comment = followed ? "Felt energetic today, adhered to diet" : "Ate outside lunch while travelling";
                diets.logDayForDate(patient1, plan1, dDate, followed, comment, w2);
                w2 -= 0.08;
            }

            // Month 3 logs (Days 61 - 90): 85% adherence
            double w3 = 73.0;
            for (int d = 45; d > 15; d--) {
                LocalDate dDate = LocalDate.now().minusDays(d);
                boolean followed = (d % 7 != 0); // ~85% followed
                String comment = followed ? "Diet going great, completed 3L water" : "Missed dinner timing";
                diets.logDayForDate(patient1, plan1, dDate, followed, comment, w3);
                w3 -= 0.05;
            }

            // Month 4 logs (Days 91 - Present): 88% adherence
            double w4 = 72.5;
            for (int d = 15; d >= 1; d--) {
                LocalDate dDate = LocalDate.now().minusDays(d);
                boolean followed = (d % 8 != 0); // ~88% followed
                String comment = followed ? "Followed complete diet plan successfully" : "Heavy workload, delayed dinner";
                diets.logDayForDate(patient1, plan1, dDate, followed, comment, w4);
                w4 -= 0.03;
            }

            // Today's log for Rahul
            diets.logDay(patient1, true, "Followed all meals except evening snack.", 72.0, 3.5);
        }

        // Seed data for Patient 2 (Priya)
        if (diets.currentPlan(patient2) == null) {
            LocalDate startDate = LocalDate.now().minusDays(20);

            DietPlanForm form2 = new DietPlanForm();
            form2.setPatientId(patient2.getId());
            form2.setStartDate(startDate);
            form2.setTitle("Low-GI Balanced PCOS Diet");
            form2.setBreakfast("Vegetable Moong Dal Chilla with Mint Chutney & Buttermilk");
            form2.setBreakfastTime("08:30");
            form2.setBreakfastQuantity("2 chillas + 1 glass buttermilk");
            form2.setBreakfastCalories(340);
            form2.setLunch("1 Jowar Roti, Cucumber Salad, Mixed Vegetable Curry, Curd");
            form2.setLunchTime("13:00");
            form2.setLunchQuantity("1 roti + 1 bowl curry + salad");
            form2.setLunchCalories(450);
            form2.setDinner("Quinoa Khichdi with Steamed Broccoli");
            form2.setDinnerTime("19:30");
            form2.setDinnerQuantity("1 bowl khichdi + broccoli");
            form2.setDinnerCalories(380);
            form2.setSnacks("Handful of soaked Walnuts & Almonds");
            form2.setSnackTime("16:30");
            form2.setSnackQuantity("6 almonds + 2 walnuts");
            form2.setSnackCalories(160);
            form2.setRestrictions("No refined flour (Maida), no dairy ice-creams, limit salt");
            form2.setFoodsToAvoid("Bakery items, sugary drinks, fried snacks");
            form2.setWaterTargetLitres(3.0);
            form2.setDailyCalories(1450);
            form2.setNotes("30 mins Yoga every morning. Hydrate regularly.");
            DietPlan plan2 = diets.assignPlan(doctor, form2);

            for (int d = 20; d >= 1; d--) {
                LocalDate dDate = LocalDate.now().minusDays(d);
                boolean followed = (d % 5 != 0);
                String comment = followed ? "Strictly adhered to low-GI items" : "Had a cheat snack in evening";
                diets.logDayForDate(patient2, plan2, dDate, followed, comment, 61.5 - (20 - d) * 0.05);
            }

            // Today's log for Priya: NO
            diets.logDay(patient2, false, "Could not follow lunch due to travel.", 61.0, 2.0);
        }

        backfillMealDetailsIfMissing(patient1);
        backfillMealDetailsIfMissing(patient2);
    }

    private void backfillMealDetailsIfMissing(UserAccount patient) {
        DietPlan plan = diets.currentPlan(patient);
        if (plan == null || plan.getBreakfastTime() != null) {
            return;
        }
        DietPlanForm form = diets.toForm(plan);
        if (form.getBreakfastTime() == null) {
            form.setBreakfastTime("08:00");
            form.setBreakfastQuantity("As prescribed");
            form.setBreakfastCalories(350);
            form.setLunchTime("13:00");
            form.setLunchQuantity("As prescribed");
            form.setLunchCalories(500);
            form.setDinnerTime("20:00");
            form.setDinnerQuantity("As prescribed");
            form.setDinnerCalories(400);
            form.setSnackTime("17:00");
            form.setSnackQuantity("As prescribed");
            form.setSnackCalories(120);
            diets.assignPlan(plan.getDoctor(), form);
        }
    }
}
