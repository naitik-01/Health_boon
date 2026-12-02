package com.dietcare.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dietcare.domain.DietLog;
import com.dietcare.domain.DietPlan;
import com.dietcare.domain.UserAccount;
import com.dietcare.repo.DietLogRepository;

@Service
public class ExcelExportService {

    private final DietLogRepository logs;
    private final DietService diets;
    private final UserService users;
    private final ProgressService progress;

    public ExcelExportService(DietLogRepository logs, DietService diets, UserService users, ProgressService progress) {
        this.logs = logs;
        this.diets = diets;
        this.users = users;
        this.progress = progress;
    }

    @Transactional(readOnly = true)
    public byte[] exportPatientReport(UserAccount doctor, UserAccount patient) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Patient Daily History");
            CellStyle headerStyle = createHeaderStyle(workbook);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("DietCare Portal - Patient History Report");
            titleCell.setCellStyle(headerStyle);

            ProgressService.PatientProgressSummary pSummary = progress.getProgressSummary(patient);

            Row info1 = sheet.createRow(2);
            info1.createCell(0).setCellValue("Patient Name:");
            info1.createCell(1).setCellValue(patient.getName());
            info1.createCell(3).setCellValue("Patient ID:");
            info1.createCell(4).setCellValue(patient.getPublicId());

            Row info2 = sheet.createRow(3);
            info2.createCell(0).setCellValue("Doctor:");
            info2.createCell(1).setCellValue(doctor.getName());
            info2.createCell(3).setCellValue("Doctor ID:");
            info2.createCell(4).setCellValue(doctor.getPublicId());

            DietPlan current = diets.currentPlan(patient);
            Row info3 = sheet.createRow(4);
            info3.createCell(0).setCellValue("Current Diet Plan:");
            info3.createCell(1).setCellValue(current != null ? current.getTitle() : "No active plan");
            info3.createCell(3).setCellValue("Overall Adherence:");
            info3.createCell(4).setCellValue(pSummary.overallAdherencePercent() + "%");

            Row info4 = sheet.createRow(5);
            info4.createCell(0).setCellValue("Current Weight (kg):");
            info4.createCell(1).setCellValue(pSummary.currentWeightKg() == null ? "N/A" : String.valueOf(pSummary.currentWeightKg()));
            info4.createCell(3).setCellValue("Goal Weight (kg):");
            info4.createCell(4).setCellValue(pSummary.goalWeightKg() == null ? "N/A" : String.valueOf(pSummary.goalWeightKg()));

            String[] headers = {
                    "Patient Name", "Patient ID", "Date", "Diet Plan", "Diet Followed",
                    "Patient Comment", "Weight (kg)", "Water (L)", "BMI", "Adherence %",
                    "Doctor", "Diet / Day Info", "Updated At"
            };
            Row headerRow = sheet.createRow(7);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            List<DietLog> patientLogs = logs.findByPatientOrderByLogDateDesc(patient);
            DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            int rowIdx = 8;
            for (DietLog log : patientLogs) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(patient.getName());
                row.createCell(1).setCellValue(patient.getPublicId());
                row.createCell(2).setCellValue(log.getLogDate().toString());
                row.createCell(3).setCellValue(log.getDietPlan() != null ? log.getDietPlan().getTitle() : "");
                row.createCell(4).setCellValue(log.isFollowed() ? "YES" : "NO");
                row.createCell(5).setCellValue(log.getComment() == null ? "" : log.getComment());
                row.createCell(6).setCellValue(log.getWeightOnDate() == null ? "" : String.valueOf(log.getWeightOnDate()));
                row.createCell(7).setCellValue(log.getWaterIntakeLitres() == null ? "" : String.valueOf(log.getWaterIntakeLitres()));
                row.createCell(8).setCellValue(pSummary.bmi() == null ? "" : String.valueOf(pSummary.bmi()));
                row.createCell(9).setCellValue(pSummary.overallAdherencePercent() + "%");
                String doctorName = log.getDoctor() != null ? log.getDoctor().getName() : doctor.getName();
                row.createCell(10).setCellValue(doctorName);
                row.createCell(11).setCellValue(log.getDietDaySummary() == null ? "" : log.getDietDaySummary());
                row.createCell(12).setCellValue(log.getUpdatedAt() == null ? "" : log.getUpdatedAt().format(dtFormatter));
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    @Transactional(readOnly = true)
    public byte[] exportAllPatientsReport(UserAccount doctor) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            List<UserAccount> patients = users.patientsOf(doctor);
            CellStyle headerStyle = createHeaderStyle(workbook);

            Sheet summarySheet = workbook.createSheet("Patients Summary");
            String[] summaryHeaders = {
                    "Patient ID", "Patient Name", "Current Diet Plan", "Overall Adherence %",
                    "Tracked Days", "Followed Days", "Missed Days", "Current Weight (kg)",
                    "Goal Weight (kg)", "Weight Change (kg)", "BMI", "Doctor"
            };
            Row headerRow = summarySheet.createRow(0);
            for (int i = 0; i < summaryHeaders.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(summaryHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (UserAccount patient : patients) {
                DietPlan current = diets.currentPlan(patient);
                ProgressService.PatientProgressSummary pSummary = progress.getProgressSummary(patient);

                Row row = summarySheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(patient.getPublicId());
                row.createCell(1).setCellValue(patient.getName());
                row.createCell(2).setCellValue(current == null ? "No plan" : current.getTitle());
                row.createCell(3).setCellValue(pSummary.overallAdherencePercent() + "%");
                row.createCell(4).setCellValue(pSummary.totalTrackedDays());
                row.createCell(5).setCellValue(pSummary.totalFollowedDays());
                row.createCell(6).setCellValue(pSummary.totalMissedDays());
                row.createCell(7).setCellValue(pSummary.currentWeightKg() == null ? "" : String.valueOf(pSummary.currentWeightKg()));
                row.createCell(8).setCellValue(pSummary.goalWeightKg() == null ? "" : String.valueOf(pSummary.goalWeightKg()));
                row.createCell(9).setCellValue(pSummary.weightChangeKg() == null ? "" : String.valueOf(pSummary.weightChangeKg()));
                row.createCell(10).setCellValue(pSummary.bmi() == null ? "" : String.valueOf(pSummary.bmi()));
                row.createCell(11).setCellValue(doctor.getName());
            }

            for (int i = 0; i < summaryHeaders.length; i++) {
                summarySheet.autoSizeColumn(i);
            }

            Sheet logsSheet = workbook.createSheet("All Daily Updates");
            String[] logHeaders = {
                    "Patient ID", "Patient Name", "Date", "Diet Plan", "Diet Followed",
                    "Patient Comment", "Weight (kg)", "Water (L)", "Doctor", "Updated At"
            };
            Row logHeaderRow = logsSheet.createRow(0);
            for (int i = 0; i < logHeaders.length; i++) {
                Cell cell = logHeaderRow.createCell(i);
                cell.setCellValue(logHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            int logRowIdx = 1;
            for (UserAccount patient : patients) {
                List<DietLog> patientLogs = logs.findByPatientOrderByLogDateDesc(patient);
                for (DietLog log : patientLogs) {
                    Row row = logsSheet.createRow(logRowIdx++);
                    row.createCell(0).setCellValue(patient.getPublicId());
                    row.createCell(1).setCellValue(patient.getName());
                    row.createCell(2).setCellValue(log.getLogDate().toString());
                    row.createCell(3).setCellValue(log.getDietPlan() != null ? log.getDietPlan().getTitle() : "");
                    row.createCell(4).setCellValue(log.isFollowed() ? "YES" : "NO");
                    row.createCell(5).setCellValue(log.getComment() == null ? "" : log.getComment());
                    row.createCell(6).setCellValue(log.getWeightOnDate() == null ? "" : String.valueOf(log.getWeightOnDate()));
                    row.createCell(7).setCellValue(log.getWaterIntakeLitres() == null ? "" : String.valueOf(log.getWaterIntakeLitres()));
                    row.createCell(8).setCellValue(log.getDoctor() != null ? log.getDoctor().getName() : doctor.getName());
                    row.createCell(9).setCellValue(log.getUpdatedAt() == null ? "" : log.getUpdatedAt().format(dtFormatter));
                }
            }

            for (int i = 0; i < logHeaders.length; i++) {
                logsSheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.TEAL.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
