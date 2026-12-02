package com.dietcare.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "diet_plans")
public class DietPlan {

    public static final int DURATION_DAYS = 90;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id")
    private UserAccount patient;

    @ManyToOne(optional = false)
    @JoinColumn(name = "doctor_id")
    private UserAccount doctor;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String breakfast;

    private String breakfastTime;

    private String breakfastQuantity;

    private Integer breakfastCalories;

    @Column(length = 2000)
    private String lunch;

    private String lunchTime;

    private String lunchQuantity;

    private Integer lunchCalories;

    @Column(length = 2000)
    private String dinner;

    private String dinnerTime;

    private String dinnerQuantity;

    private Integer dinnerCalories;

    @Column(length = 2000)
    private String snacks;

    private String snackTime;

    private String snackQuantity;

    private Integer snackCalories;

    @Column(length = 2000)
    private String restrictions;

    @Column(length = 2000)
    private String foodsToAvoid;

    private Double waterTargetLitres;

    private Integer dailyCalories;

    @Column(length = 2000)
    private String notes;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public UserAccount getPatient() {
        return patient;
    }

    public void setPatient(UserAccount patient) {
        this.patient = patient;
    }

    public UserAccount getDoctor() {
        return doctor;
    }

    public void setDoctor(UserAccount doctor) {
        this.doctor = doctor;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBreakfast() {
        return breakfast;
    }

    public void setBreakfast(String breakfast) {
        this.breakfast = breakfast;
    }

    public String getBreakfastTime() {
        return breakfastTime;
    }

    public void setBreakfastTime(String breakfastTime) {
        this.breakfastTime = breakfastTime;
    }

    public String getBreakfastQuantity() {
        return breakfastQuantity;
    }

    public void setBreakfastQuantity(String breakfastQuantity) {
        this.breakfastQuantity = breakfastQuantity;
    }

    public Integer getBreakfastCalories() {
        return breakfastCalories;
    }

    public void setBreakfastCalories(Integer breakfastCalories) {
        this.breakfastCalories = breakfastCalories;
    }

    public String getLunch() {
        return lunch;
    }

    public void setLunch(String lunch) {
        this.lunch = lunch;
    }

    public String getLunchTime() {
        return lunchTime;
    }

    public void setLunchTime(String lunchTime) {
        this.lunchTime = lunchTime;
    }

    public String getLunchQuantity() {
        return lunchQuantity;
    }

    public void setLunchQuantity(String lunchQuantity) {
        this.lunchQuantity = lunchQuantity;
    }

    public Integer getLunchCalories() {
        return lunchCalories;
    }

    public void setLunchCalories(Integer lunchCalories) {
        this.lunchCalories = lunchCalories;
    }

    public String getDinner() {
        return dinner;
    }

    public void setDinner(String dinner) {
        this.dinner = dinner;
    }

    public String getDinnerTime() {
        return dinnerTime;
    }

    public void setDinnerTime(String dinnerTime) {
        this.dinnerTime = dinnerTime;
    }

    public String getDinnerQuantity() {
        return dinnerQuantity;
    }

    public void setDinnerQuantity(String dinnerQuantity) {
        this.dinnerQuantity = dinnerQuantity;
    }

    public Integer getDinnerCalories() {
        return dinnerCalories;
    }

    public void setDinnerCalories(Integer dinnerCalories) {
        this.dinnerCalories = dinnerCalories;
    }

    public String getSnacks() {
        return snacks;
    }

    public void setSnacks(String snacks) {
        this.snacks = snacks;
    }

    public String getSnackTime() {
        return snackTime;
    }

    public void setSnackTime(String snackTime) {
        this.snackTime = snackTime;
    }

    public String getSnackQuantity() {
        return snackQuantity;
    }

    public void setSnackQuantity(String snackQuantity) {
        this.snackQuantity = snackQuantity;
    }

    public Integer getSnackCalories() {
        return snackCalories;
    }

    public void setSnackCalories(Integer snackCalories) {
        this.snackCalories = snackCalories;
    }

    public Integer totalMealCalories() {
        int total = 0;
        if (breakfastCalories != null) total += breakfastCalories;
        if (lunchCalories != null) total += lunchCalories;
        if (dinnerCalories != null) total += dinnerCalories;
        if (snackCalories != null) total += snackCalories;
        return total == 0 ? dailyCalories : total;
    }

    public String getRestrictions() {
        return restrictions;
    }

    public void setRestrictions(String restrictions) {
        this.restrictions = restrictions;
    }

    public String getFoodsToAvoid() {
        return foodsToAvoid;
    }

    public void setFoodsToAvoid(String foodsToAvoid) {
        this.foodsToAvoid = foodsToAvoid;
    }

    public Double getWaterTargetLitres() {
        return waterTargetLitres;
    }

    public void setWaterTargetLitres(Double waterTargetLitres) {
        this.waterTargetLitres = waterTargetLitres;
    }

    public Integer getDailyCalories() {
        return dailyCalories;
    }

    public void setDailyCalories(Integer dailyCalories) {
        this.dailyCalories = dailyCalories;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
