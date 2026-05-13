package com.healthtracker.service;

import com.healthtracker.model.Metric;
import com.healthtracker.repository.MetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final MetricRepository metricRepository;
    private final GoalService goalService;

    public List<Map<String, Object>> getPredictiveAlerts(String userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String sevenDaysAgo = LocalDate.now().minusDays(6).format(DateTimeFormatter.ISO_LOCAL_DATE);

        Map<String, Double> goalMap = goalService.getGoalMap(userId);
        List<Map<String, Object>> alerts = new ArrayList<>();

        // Steps alerts
        List<Metric> stepsMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "steps", sevenDaysAgo, today);
        if (!stepsMetrics.isEmpty()) {
            double avgSteps = stepsMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            double stepsGoal = goalMap.getOrDefault("steps", 10000.0);
            if (avgSteps < stepsGoal * 0.3) {
                alerts.add(createAlert("critical", "Very Low Activity",
                        "Your steps are critically low (" + (int) avgSteps + " avg). This level of inactivity increases risk of cardiovascular disease.",
                        "steps", "high"));
            } else if (avgSteps < stepsGoal * 0.6) {
                alerts.add(createAlert("warning", "Below Activity Target",
                        "You're averaging " + (int) avgSteps + " steps/day — below your goal of " + (int) stepsGoal + ". Try adding short walks.",
                        "steps", "medium"));
            }
        }

        // Sleep alerts
        List<Metric> sleepMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "sleep", sevenDaysAgo, today);
        if (!sleepMetrics.isEmpty()) {
            double avgSleep = sleepMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            if (avgSleep < 5) {
                alerts.add(createAlert("critical", "Severe Sleep Deprivation",
                        "Averaging only " + String.format("%.1f", avgSleep) + " hours of sleep. Chronic sleep deprivation seriously impacts health.",
                        "sleep", "high"));
            } else if (avgSleep < 6.5) {
                alerts.add(createAlert("warning", "Insufficient Sleep",
                        "You're averaging " + String.format("%.1f", avgSleep) + " hours. Adults need 7-9 hours for optimal function.",
                        "sleep", "medium"));
            }
        }

        // Water alerts
        List<Metric> waterMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "water", sevenDaysAgo, today);
        if (!waterMetrics.isEmpty()) {
            double avgWater = waterMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            double waterGoal = goalMap.getOrDefault("water", 2500.0);
            if (avgWater < waterGoal * 0.5) {
                alerts.add(createAlert("critical", "Dehydration Risk",
                        "You're drinking only " + (int) avgWater + "ml/day on average. Serious dehydration risk!",
                        "water", "high"));
            } else if (avgWater < waterGoal * 0.75) {
                alerts.add(createAlert("warning", "Low Water Intake",
                        "Averaging " + (int) avgWater + "ml/day. Aim for at least " + (int) waterGoal + "ml.",
                        "water", "medium"));
            }
        }

        // Heart rate alerts
        List<Metric> hrMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "heartRate", sevenDaysAgo, today);
        if (!hrMetrics.isEmpty()) {
            double avgHr = hrMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            if (avgHr > 110) {
                alerts.add(createAlert("critical", "Elevated Resting Heart Rate",
                        "Average heart rate of " + (int) avgHr + " bpm is dangerously high. Consult a healthcare provider.",
                        "heartRate", "high"));
            } else if (avgHr > 100) {
                alerts.add(createAlert("warning", "High Heart Rate",
                        "Your resting heart rate of " + (int) avgHr + " bpm is above normal (60-100 bpm).",
                        "heartRate", "medium"));
            }
        }

        // Exercise alerts
        List<Metric> exerciseMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "exercise", sevenDaysAgo, today);
        if (!exerciseMetrics.isEmpty()) {
            double avgExercise = exerciseMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            double exerciseGoal = goalMap.getOrDefault("exercise", 30.0);
            if (avgExercise < exerciseGoal * 0.3) {
                alerts.add(createAlert("warning", "Minimal Exercise",
                        "Averaging only " + String.format("%.0f", avgExercise) + " minutes of exercise/day. WHO recommends 150 min/week.",
                        "exercise", "medium"));
            }
        } else {
            alerts.add(createAlert("info", "No Exercise Logged",
                    "No exercise recorded this week. Even 20-30 minutes of daily activity improves health significantly.",
                    "exercise", "low"));
        }

        // Calorie balance alerts
        List<Metric> calorieMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "calories", sevenDaysAgo, today);
        if (!calorieMetrics.isEmpty()) {
            double avgCalories = calorieMetrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            double calorieGoal = goalMap.getOrDefault("calories", 2000.0);
            if (avgCalories > calorieGoal * 1.3) {
                alerts.add(createAlert("warning", "High Calorie Intake",
                        "You're consuming " + (int) avgCalories + " kcal/day on average — significantly above your goal of " + (int) calorieGoal + " kcal.",
                        "calories", "medium"));
            }
        }

        // Weight trend alert
        List<Metric> weightMetrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, "weight", sevenDaysAgo, today);
        if (weightMetrics.size() >= 3) {
            weightMetrics.sort(Comparator.comparing(Metric::getDate));
            double first = weightMetrics.get(0).getValue();
            double last = weightMetrics.get(weightMetrics.size() - 1).getValue();
            double change = last - first;
            if (Math.abs(change) > 2) {
                String direction = change > 0 ? "gained" : "lost";
                String severity = Math.abs(change) > 3 ? "warning" : "info";
                alerts.add(createAlert(severity, "Rapid Weight Change",
                        "You've " + direction + " " + String.format("%.1f", Math.abs(change)) + " kg this week. Rapid changes may indicate health issues.",
                        "weight", Math.abs(change) > 3 ? "medium" : "low"));
            }
        }

        // Positive reinforcement alert if all is well
        if (alerts.isEmpty()) {
            alerts.add(createAlert("success", "All Metrics Look Good",
                    "Your health metrics are within healthy ranges. Keep up the great work!",
                    "general", "low"));
        }

        return alerts;
    }

    public List<Map<String, Object>> getAdaptiveGoals(String userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String fourteenDaysAgo = LocalDate.now().minusDays(13).format(DateTimeFormatter.ISO_LOCAL_DATE);

        Map<String, Double> goalMap = goalService.getGoalMap(userId);
        List<Map<String, Object>> suggestions = new ArrayList<>();

        List<String> metricTypes = List.of("steps", "calories", "water", "sleep", "exercise");

        for (String type : metricTypes) {
            List<Metric> metrics = metricRepository.findByUserIdAndTypeAndDateBetween(userId, type, fourteenDaysAgo, today);

            if (metrics.isEmpty()) continue;

            double avg14Day = metrics.stream().mapToDouble(Metric::getValue).average().orElse(0);
            double currentGoal = goalMap.getOrDefault(type, 0.0);

            if (currentGoal <= 0) continue;

            double ratio = avg14Day / currentGoal;
            double gap = Math.abs(ratio - 1);

            if (gap > 0.1) {
                Map<String, Object> suggestion = new HashMap<>();
                suggestion.put("type", type);
                suggestion.put("currentGoal", currentGoal);
                suggestion.put("avg14Day", avg14Day);
                suggestion.put("ratio", ratio);

                if (ratio < 0.9) {
                    // User is consistently below goal — suggest lowering by 10-15%
                    double suggestedGoal = Math.round(currentGoal * 0.90 * 10) / 10.0;
                    suggestion.put("suggestedGoal", suggestedGoal);
                    suggestion.put("direction", "decrease");
                    suggestion.put("reason", "Your 14-day average (" + String.format("%.0f", avg14Day) + ") is consistently below your goal. "
                            + "A more achievable target of " + suggestedGoal + " may help build momentum.");
                    suggestion.put("adjustmentPercent", -10);
                } else {
                    // User is consistently above goal — suggest raising by 10-15%
                    double suggestedGoal = Math.round(currentGoal * 1.12 * 10) / 10.0;
                    suggestion.put("suggestedGoal", suggestedGoal);
                    suggestion.put("direction", "increase");
                    suggestion.put("reason", "You're consistently exceeding your " + type + " goal. "
                            + "Challenge yourself with a new target of " + suggestedGoal + ".");
                    suggestion.put("adjustmentPercent", 12);
                }

                suggestions.add(suggestion);
            }
        }

        if (suggestions.isEmpty()) {
            Map<String, Object> info = new HashMap<>();
            info.put("message", "Your goals are well-aligned with your activity over the past 14 days. No adjustments needed.");
            info.put("type", "info");
            suggestions.add(info);
        }

        return suggestions;
    }

    private Map<String, Object> createAlert(String severity, String title, String message,
                                             String metric, String priority) {
        Map<String, Object> alert = new HashMap<>();
        alert.put("severity", severity);
        alert.put("title", title);
        alert.put("message", message);
        alert.put("metric", metric);
        alert.put("priority", priority);
        alert.put("timestamp", LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        return alert;
    }
}
