package com.healthtracker.service;

import com.healthtracker.dto.NutritionRequest;
import com.healthtracker.model.Nutrition;
import com.healthtracker.repository.NutritionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NutritionService {

    private final NutritionRepository nutritionRepository;

    public Map<String, Object> getTodayNutrition(String userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        List<Nutrition> meals = nutritionRepository.findByUserIdAndDate(userId, today);

        Map<String, Double> totals = computeTotals(meals);

        Map<String, Object> result = new HashMap<>();
        result.put("meals", meals);
        result.put("todayTotals", totals);
        result.put("date", today);
        return result;
    }

    public Nutrition logMeal(String userId, NutritionRequest request) {
        String date = request.getDate() != null ? request.getDate()
                : LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        Nutrition nutrition = Nutrition.builder()
                .userId(userId)
                .mealName(request.getMealName())
                .mealType(request.getMealType())
                .calories(request.getCalories() != null ? request.getCalories() : 0.0)
                .protein(request.getProtein() != null ? request.getProtein() : 0.0)
                .carbs(request.getCarbs() != null ? request.getCarbs() : 0.0)
                .fats(request.getFats() != null ? request.getFats() : 0.0)
                .fiber(request.getFiber() != null ? request.getFiber() : 0.0)
                .note(request.getNote())
                .date(date)
                .build();

        return nutritionRepository.save(nutrition);
    }

    public void deleteMeal(String userId, String id) {
        Nutrition nutrition = nutritionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meal not found"));

        if (!nutrition.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        nutritionRepository.deleteById(id);
    }

    public List<Map<String, Object>> getWeeklyNutrition(String userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String sevenDaysAgo = LocalDate.now().minusDays(6).format(DateTimeFormatter.ISO_LOCAL_DATE);

        List<Nutrition> weekMeals = nutritionRepository.findByUserIdAndDateBetween(userId, sevenDaysAgo, today);

        Map<String, List<Nutrition>> byDate = weekMeals.stream()
                .collect(Collectors.groupingBy(Nutrition::getDate));

        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            String date = LocalDate.now().minusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE);
            List<Nutrition> dayMeals = byDate.getOrDefault(date, new ArrayList<>());
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date);
            dayData.put("meals", dayMeals);
            dayData.put("totals", computeTotals(dayMeals));
            result.add(dayData);
        }

        return result;
    }

    public List<Nutrition> getAllNutrition(String userId) {
        return nutritionRepository.findByUserId(userId);
    }

    private Map<String, Double> computeTotals(List<Nutrition> meals) {
        Map<String, Double> totals = new HashMap<>();
        totals.put("calories", meals.stream().mapToDouble(n -> n.getCalories() != null ? n.getCalories() : 0).sum());
        totals.put("protein", meals.stream().mapToDouble(n -> n.getProtein() != null ? n.getProtein() : 0).sum());
        totals.put("carbs", meals.stream().mapToDouble(n -> n.getCarbs() != null ? n.getCarbs() : 0).sum());
        totals.put("fats", meals.stream().mapToDouble(n -> n.getFats() != null ? n.getFats() : 0).sum());
        totals.put("fiber", meals.stream().mapToDouble(n -> n.getFiber() != null ? n.getFiber() : 0).sum());
        return totals;
    }
}
