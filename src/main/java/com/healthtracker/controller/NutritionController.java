package com.healthtracker.controller;

import com.healthtracker.dto.NutritionRequest;
import com.healthtracker.model.Nutrition;
import com.healthtracker.service.NutritionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final NutritionService nutritionService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getTodayNutrition(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            Map<String, Object> data = nutritionService.getTodayNutrition(userDetails.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", data);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> logMeal(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody NutritionRequest request) {
        try {
            Nutrition nutrition = nutritionService.logMeal(userDetails.getUsername(), request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", nutrition);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteMeal(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id) {
        try {
            nutritionService.deleteMeal(userDetails.getUsername(), id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Meal deleted successfully");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/weekly")
    public ResponseEntity<Map<String, Object>> getWeeklyNutrition(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<Map<String, Object>> data = nutritionService.getWeeklyNutrition(userDetails.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", data);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
