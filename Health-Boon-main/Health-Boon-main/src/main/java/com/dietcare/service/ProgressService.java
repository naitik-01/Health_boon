package com.dietcare.service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dietcare.domain.DietLog;
import com.dietcare.domain.PatientProfile;
import com.dietcare.domain.UserAccount;
import com.dietcare.repo.DietLogRepository;

@Service
@Transactional(readOnly = true)
public class ProgressService {

    private final DietLogRepository logs;
    private final ProfileService profiles;
    private final UserService users;

    public ProgressService(DietLogRepository logs, ProfileService profiles, UserService users) {
        this.logs = logs;
        this.profiles = profiles;
        this.users = users;
    }

    public PatientProgressSummary getProgressSummary(UserAccount patient) {
        List<DietLog> allLogs = logs.findByPatientOrderByLogDateDesc(patient);

        long totalTracked = allLogs.size();
        long totalFollowed = allLogs.stream().filter(DietLog::isFollowed).count();
        long totalMissed = totalTracked - totalFollowed;
        int overallAdherence = totalTracked == 0 ? 0 : (int) Math.round((totalFollowed * 100.0) / totalTracked);

        PatientProfile profile = profiles.getPatientProfile(patient);
        Double currentWeight = profile.getCurrentWeightKg();

        List<DietLog> chronological = new ArrayList<>(allLogs);
        chronological.sort(Comparator.comparing(DietLog::getLogDate));

        Double firstLoggedWeight = chronological.stream()
                .map(DietLog::getWeightOnDate)
                .filter(w -> w != null)
                .findFirst()
                .orElse(null);

        Double latestLoggedWeight = allLogs.stream()
                .map(DietLog::getWeightOnDate)
                .filter(w -> w != null)
                .findFirst()
                .orElse(null);

        if (latestLoggedWeight != null) {
            currentWeight = latestLoggedWeight;
        }

        Double weightChangeKg = null;
        if (currentWeight != null && firstLoggedWeight != null) {
            weightChangeKg = Math.round((currentWeight - firstLoggedWeight) * 10.0) / 10.0;
        }

        Double bmi = null;
        if (currentWeight != null && profile.getHeightCm() != null && profile.getHeightCm() > 0) {
            double heightM = profile.getHeightCm() / 100.0;
            bmi = Math.round((currentWeight / (heightM * heightM)) * 10.0) / 10.0;
        }

        List<MonthlyProgress> monthlyBreakdown = calculateMonthlyBreakdown(allLogs);
        ChartData chartData = prepareChartData(allLogs, monthlyBreakdown);

        return new PatientProgressSummary(
                totalTracked,
                totalFollowed,
                totalMissed,
                overallAdherence,
                currentWeight,
                profile.getGoalWeightKg(),
                firstLoggedWeight,
                weightChangeKg,
                profile.getHeightCm(),
                profile.getAge(),
                bmi,
                monthlyBreakdown,
                chartData
        );
    }

    public List<MonthlyProgress> clinicMonthlyBreakdown(UserAccount doctor) {
        List<DietLog> all = new ArrayList<>();
        for (UserAccount patient : users.patientsOf(doctor)) {
            all.addAll(logs.findByPatientOrderByLogDateDesc(patient));
        }
        return calculateMonthlyBreakdown(all);
    }

    public int clinicOverallAdherence(List<PatientProgressSummary> summaries) {
        List<PatientProgressSummary> withData = summaries.stream()
                .filter(s -> s.totalTrackedDays() > 0)
                .toList();
        if (withData.isEmpty()) {
            return 0;
        }
        double avg = withData.stream().mapToInt(PatientProgressSummary::overallAdherencePercent).average().orElse(0);
        return (int) Math.round(avg);
    }

    public List<MonthlyProgress> calculateMonthlyBreakdown(List<DietLog> allLogs) {
        if (allLogs == null || allLogs.isEmpty()) {
            return List.of();
        }

        Map<YearMonth, List<DietLog>> grouped = allLogs.stream()
                .collect(Collectors.groupingBy(log -> YearMonth.from(log.getLogDate()), TreeMap::new, Collectors.toList()));

        List<YearMonth> sortedMonths = new ArrayList<>(grouped.keySet());
        List<MonthlyProgress> result = new ArrayList<>();
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMM yyyy");

        int month1Adherence = 0;
        int month2Adherence = 0;

        for (int i = 0; i < sortedMonths.size(); i++) {
            YearMonth ym = sortedMonths.get(i);
            List<DietLog> monthLogs = grouped.get(ym);
            long tracked = monthLogs.size();
            long followed = monthLogs.stream().filter(DietLog::isFollowed).count();
            int adherence = tracked == 0 ? 0 : (int) Math.round((followed * 100.0) / tracked);

            int monthNumber = i + 1;
            String label = "Month " + monthNumber + " (" + ym.format(monthFormatter) + ")";

            Integer diffVsMonth1 = null;
            Integer diffVsMonth2 = null;
            Integer diffVsPrevMonth = null;

            if (monthNumber == 1) {
                month1Adherence = adherence;
            } else if (monthNumber == 2) {
                diffVsMonth1 = adherence - month1Adherence;
                diffVsPrevMonth = diffVsMonth1;
                month2Adherence = adherence;
            } else if (monthNumber == 3) {
                diffVsMonth1 = adherence - month1Adherence;
                diffVsMonth2 = adherence - month2Adherence;
                diffVsPrevMonth = adherence - month2Adherence;
            } else {
                int prevAdherence = result.get(i - 1).adherencePercent();
                diffVsPrevMonth = adherence - prevAdherence;
                diffVsMonth1 = adherence - month1Adherence;
            }

            result.add(new MonthlyProgress(
                    monthNumber,
                    ym.toString(),
                    label,
                    tracked,
                    followed,
                    adherence,
                    diffVsMonth1,
                    diffVsMonth2,
                    diffVsPrevMonth
            ));
        }

        return result;
    }

    private ChartData prepareChartData(List<DietLog> allLogs, List<MonthlyProgress> monthly) {
        if (allLogs == null || allLogs.isEmpty()) {
            return new ChartData(List.of(), List.of(), List.of(), List.of(), List.of());
        }

        List<DietLog> sortedChronological = new ArrayList<>(allLogs);
        sortedChronological.sort(Comparator.comparing(DietLog::getLogDate));
        if (sortedChronological.size() > 30) {
            sortedChronological = sortedChronological.subList(sortedChronological.size() - 30, sortedChronological.size());
        }

        List<String> dates = new ArrayList<>();
        List<Integer> statusValues = new ArrayList<>();
        List<Double> weightValues = new ArrayList<>();
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("dd MMM");

        for (DietLog log : sortedChronological) {
            dates.add(log.getLogDate().format(dayFmt));
            statusValues.add(log.isFollowed() ? 100 : 0);
            weightValues.add(log.getWeightOnDate());
        }

        List<String> monthlyLabels = monthly.stream().map(MonthlyProgress::monthLabel).toList();
        List<Integer> monthlyPercents = monthly.stream().map(MonthlyProgress::adherencePercent).toList();

        return new ChartData(dates, statusValues, weightValues, monthlyLabels, monthlyPercents);
    }

    public record MonthlyProgress(
            int monthNumber,
            String yearMonthKey,
            String monthLabel,
            long trackedDays,
            long followedDays,
            int adherencePercent,
            Integer diffVsMonth1,
            Integer diffVsMonth2,
            Integer diffVsPrevMonth
    ) {
        public String formatDiff(Integer diff) {
            if (diff == null) {
                return null;
            }
            return (diff >= 0 ? "+" : "") + diff + " pp";
        }
    }

    public record ChartData(
            List<String> labels,
            List<Integer> adherencePoints,
            List<Double> weightPoints,
            List<String> monthlyLabels,
            List<Integer> monthlyAdherence
    ) {}

    public record PatientProgressSummary(
            long totalTrackedDays,
            long totalFollowedDays,
            long totalMissedDays,
            int overallAdherencePercent,
            Double currentWeightKg,
            Double goalWeightKg,
            Double startingWeightKg,
            Double weightChangeKg,
            Double heightCm,
            Integer age,
            Double bmi,
            List<MonthlyProgress> monthlyBreakdown,
            ChartData chartData
    ) {}
}
