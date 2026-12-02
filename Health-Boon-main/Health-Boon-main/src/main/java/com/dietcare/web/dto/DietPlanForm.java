package com.dietcare.web.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DietPlanForm {

    private Long id;

    @NotNull
    private Long patientId;

    @NotNull
    private LocalDate startDate = LocalDate.now();

    private LocalDate endDate;

    @NotBlank
    private String title;

    @NotBlank
    private String breakfast;

    private String breakfastTime;

    private String breakfastQuantity;

    private Integer breakfastCalories;

    @NotBlank
    private String lunch;

    private String lunchTime;

    private String lunchQuantity;

    private Integer lunchCalories;

    @NotBlank
    private String dinner;

    private String dinnerTime;

    private String dinnerQuantity;

    private Integer dinnerCalories;

    private String snacks;

    private String snackTime;

    private String snackQuantity;

    private Integer snackCalories;

    private String restrictions;

    private String foodsToAvoid;

    private Double waterTargetLitres = 3.0;

    private Integer dailyCalories;

    private String notes;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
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
}
