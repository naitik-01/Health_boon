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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "diet_logs", uniqueConstraints = @UniqueConstraint(columnNames = {"diet_plan_id", "log_date"}))
public class DietLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "diet_plan_id")
    private DietPlan dietPlan;

    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id")
    private UserAccount patient;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private UserAccount doctor;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(nullable = false)
    private boolean followed;

    @Column(length = 1000)
    private String comment;

    @Column(length = 4000)
    private String dietDaySummary;

    private Double weightOnDate;

    private Double waterIntakeLitres;

    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public DietPlan getDietPlan() {
        return dietPlan;
    }

    public void setDietPlan(DietPlan dietPlan) {
        this.dietPlan = dietPlan;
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

    public LocalDate getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDate logDate) {
        this.logDate = logDate;
    }

    public boolean isFollowed() {
        return followed;
    }

    public void setFollowed(boolean followed) {
        this.followed = followed;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getDietDaySummary() {
        return dietDaySummary;
    }

    public void setDietDaySummary(String dietDaySummary) {
        this.dietDaySummary = dietDaySummary;
    }

    public Double getWeightOnDate() {
        return weightOnDate;
    }

    public void setWeightOnDate(Double weightOnDate) {
        this.weightOnDate = weightOnDate;
    }

    public Double getWaterIntakeLitres() {
        return waterIntakeLitres;
    }

    public void setWaterIntakeLitres(Double waterIntakeLitres) {
        this.waterIntakeLitres = waterIntakeLitres;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
