package com.healthtracker.service;

import com.healthtracker.dto.GoalRequest;
import com.healthtracker.model.Goal;
import com.healthtracker.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;

    private static final Map<String, double[]> DEFAULT_GOALS = new HashMap<>();

    static {
        // [target, unit placeholder index] — units stored separately
        DEFAULT_GOALS.put("steps", new double[]{10000});
        DEFAULT_GOALS.put("calories", new double[]{2000});
        DEFAULT_GOALS.put("water", new double[]{2500});
        DEFAULT_GOALS.put("sleep", new double[]{8});
        DEFAULT_GOALS.put("weight", new double[]{70});
        DEFAULT_GOALS.put("heartRate", new double[]{70});
        DEFAULT_GOALS.put("exercise", new double[]{30});
    }

    private static final Map<String, String> DEFAULT_UNITS = Map.of(
            "steps", "steps",
            "calories", "kcal",
            "water", "ml",
            "sleep", "hours",
            "weight", "kg",
            "heartRate", "bpm",
            "exercise", "minutes"
    );

    public List<Map<String, Object>> getGoals(String userId) {
        List<Goal> dbGoals = goalRepository.findByUserId(userId);
        Map<String, Goal> dbGoalMap = dbGoals.stream()
                .collect(Collectors.toMap(Goal::getType, g -> g));

        return DEFAULT_GOALS.keySet().stream().map(type -> {
            Map<String, Object> goalData = new HashMap<>();
            if (dbGoalMap.containsKey(type)) {
                Goal g = dbGoalMap.get(type);
                goalData.put("id", g.getId());
                goalData.put("userId", g.getUserId());
                goalData.put("type", g.getType());
                goalData.put("target", g.getTarget());
                goalData.put("unit", g.getUnit());
            } else {
                goalData.put("type", type);
                goalData.put("target", DEFAULT_GOALS.get(type)[0]);
                goalData.put("unit", DEFAULT_UNITS.get(type));
            }
            return goalData;
        }).collect(Collectors.toList());
    }

    public Goal upsertGoal(String userId, String type, GoalRequest request) {
        Optional<Goal> existing = goalRepository.findByUserIdAndType(userId, type);

        if (existing.isPresent()) {
            Goal goal = existing.get();
            if (request.getTarget() != null) goal.setTarget(request.getTarget());
            if (request.getUnit() != null) goal.setUnit(request.getUnit());
            return goalRepository.save(goal);
        } else {
            Goal goal = Goal.builder()
                    .userId(userId)
                    .type(type)
                    .target(request.getTarget() != null ? request.getTarget() : DEFAULT_GOALS.getOrDefault(type, new double[]{0})[0])
                    .unit(request.getUnit() != null ? request.getUnit() : DEFAULT_UNITS.getOrDefault(type, ""))
                    .build();
            return goalRepository.save(goal);
        }
    }

    public Map<String, Double> getGoalMap(String userId) {
        List<Goal> goals = goalRepository.findByUserId(userId);
        Map<String, Double> map = new HashMap<>();
        // Start with defaults
        DEFAULT_GOALS.forEach((k, v) -> map.put(k, v[0]));
        // Override with user-set goals
        goals.forEach(g -> map.put(g.getType(), g.getTarget()));
        return map;
    }
}
