package com.healthtracker.service;

import com.healthtracker.model.Goal;
import com.healthtracker.model.Metric;
import com.healthtracker.repository.GoalRepository;
import com.healthtracker.repository.MetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final MetricRepository metricRepository;
    private final GoalRepository goalRepository;

    private static final List<String> METRIC_TYPES = List.of(
            "steps", "calories", "water", "sleep", "weight", "heartRate", "exercise"
    );

    public Map<String, Object> getSummary(String userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String sevenDaysAgo = LocalDate.now().minusDays(6).format(DateTimeFormatter.ISO_LOCAL_DATE);

        Map<String, Object> todayValues = new HashMap<>();
        Map<String, List<Double>> weeklyArrays = new HashMap<>();

        // Build 7 day date list
        List<String> last7Days = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            last7Days.add(LocalDate.now().minusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
        }

        List<Goal> goals = goalRepository.findByUserId(userId);
        Map<String, Double> goalMap = goals.stream()
                .collect(Collectors.toMap(Goal::getType, Goal::getTarget));

        double healthScore = 0;
        int scoreComponents = 0;

        for (String type : METRIC_TYPES) {
            List<Metric> weekMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(
                    userId, type, sevenDaysAgo, today);

            // Build daily map
            Map<String, Double> dailyMap = new HashMap<>();
            for (Metric m : weekMetrics) {
                dailyMap.merge(m.getDate(), m.getValue(), Double::sum);
            }

            // Today's value
            Double todayValue = dailyMap.getOrDefault(today, 0.0);
            todayValues.put(type, todayValue);

            // 7-day array
            List<Double> weeklyArray = last7Days.stream()
                    .map(d -> dailyMap.getOrDefault(d, 0.0))
                    .collect(Collectors.toList());
            weeklyArrays.put(type, weeklyArray);

            // Compute health score component
            if (goalMap.containsKey(type)) {
                double goal = goalMap.get(type);
                if (goal > 0) {
                    double ratio = todayValue / goal;
                    // For weight and heartRate, being near goal is good
                    double score;
                    if (type.equals("weight") || type.equals("heartRate")) {
                        score = Math.max(0, 1 - Math.abs(ratio - 1)) * 100;
                    } else {
                        score = Math.min(ratio, 1.5) * 100 / 1.5;
                    }
                    healthScore += score;
                    scoreComponents++;
                }
            }
        }

        int finalHealthScore = scoreComponents > 0 ? (int) Math.round(healthScore / scoreComponents) : 50;
        finalHealthScore = Math.max(0, Math.min(100, finalHealthScore));

        Map<String, Object> summary = new HashMap<>();
        summary.put("today", todayValues);
        summary.put("weekly", weeklyArrays);
        summary.put("healthScore", finalHealthScore);
        summary.put("date", today);

        return summary;
    }

    public List<Map<String, Object>> getInsights(String userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String sevenDaysAgo = LocalDate.now().minusDays(6).format(DateTimeFormatter.ISO_LOCAL_DATE);

        List<Map<String, Object>> insights = new ArrayList<>();

        List<Goal> goals = goalRepository.findByUserId(userId);
        Map<String, Double> goalMap = goals.stream()
                .collect(Collectors.toMap(Goal::getType, Goal::getTarget));

        // Steps insights
        List<Metric> stepsMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "steps", sevenDaysAgo, today);
        if (!stepsMetrics.isEmpty()) {
            double avgSteps = stepsMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            double stepsGoal = goalMap.getOrDefault("steps", 10000.0);
            if (avgSteps < stepsGoal * 0.5) {
                insights.add(createInsight("warning", "Low Activity",
                    "Your average steps (" + (int) avgSteps + ") are well below your goal of " + (int) stepsGoal + ". Try taking short walks throughout the day.", "steps"));
            } else if (avgSteps >= stepsGoal) {
                insights.add(createInsight("success", "Great Activity Level",
                    "You've been meeting your step goal! Keep it up to maintain cardiovascular health.", "steps"));
            } else {
                insights.add(createInsight("info", "Almost There",
                    "You're averaging " + (int) avgSteps + " steps. Just a little more to hit your goal of " + (int) stepsGoal + "!", "steps"));
            }
        }

        // Sleep insights
        List<Metric> sleepMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "sleep", sevenDaysAgo, today);
        if (!sleepMetrics.isEmpty()) {
            double avgSleep = sleepMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            if (avgSleep < 6) {
                insights.add(createInsight("warning", "Insufficient Sleep",
                    "You're averaging only " + String.format("%.1f", avgSleep) + " hours of sleep. Adults need 7-9 hours for optimal health.", "sleep"));
            } else if (avgSleep >= 7 && avgSleep <= 9) {
                insights.add(createInsight("success", "Healthy Sleep Pattern",
                    "Your sleep average of " + String.format("%.1f", avgSleep) + " hours is within the recommended range.", "sleep"));
            } else if (avgSleep > 9) {
                insights.add(createInsight("info", "Extended Sleep",
                    "You're averaging " + String.format("%.1f", avgSleep) + " hours of sleep. While rest is important, too much can indicate other issues.", "sleep"));
            }
        }

        // Water insights
        List<Metric> waterMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "water", sevenDaysAgo, today);
        if (!waterMetrics.isEmpty()) {
            double avgWater = waterMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            double waterGoal = goalMap.getOrDefault("water", 2500.0);
            if (avgWater < waterGoal * 0.7) {
                insights.add(createInsight("warning", "Dehydration Risk",
                    "You're averaging " + (int) avgWater + "ml of water daily. Aim for " + (int) waterGoal + "ml to stay hydrated.", "water"));
            } else {
                insights.add(createInsight("success", "Good Hydration",
                    "You're staying well hydrated! Keep drinking water regularly throughout the day.", "water"));
            }
        }

        // Heart rate insights
        List<Metric> hrMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "heartRate", sevenDaysAgo, today);
        if (!hrMetrics.isEmpty()) {
            double avgHr = hrMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            if (avgHr > 100) {
                insights.add(createInsight("warning", "Elevated Heart Rate",
                    "Your average resting heart rate of " + (int) avgHr + " bpm is elevated. Consider stress reduction and more aerobic exercise.", "heartRate"));
            } else if (avgHr >= 60 && avgHr <= 100) {
                insights.add(createInsight("success", "Healthy Heart Rate",
                    "Your resting heart rate of " + (int) avgHr + " bpm is in the normal range.", "heartRate"));
            } else if (avgHr < 60) {
                insights.add(createInsight("info", "Athletic Heart Rate",
                    "Your heart rate of " + (int) avgHr + " bpm suggests good cardiovascular fitness.", "heartRate"));
            }
        }

        if (insights.isEmpty()) {
            insights.add(createInsight("info", "Start Tracking",
                "Begin logging your daily metrics to receive personalized health insights.", "general"));
        }

        return insights;
    }

    private Map<String, Object> createInsight(String type, String title, String message, String metric) {
        Map<String, Object> insight = new HashMap<>();
        insight.put("type", type);
        insight.put("title", title);
        insight.put("message", message);
        insight.put("metric", metric);
        return insight;
    }
}
