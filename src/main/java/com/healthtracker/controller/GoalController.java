package com.healthtracker.controller;

import com.healthtracker.dto.GoalRequest;
import com.healthtracker.model.Goal;
import com.healthtracker.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getGoals(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<Map<String, Object>> goals = goalService.getGoals(userDetails.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", goals);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{type}")
    public ResponseEntity<Map<String, Object>> upsertGoal(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String type,
            @RequestBody GoalRequest request) {
        try {
            Goal goal = goalService.upsertGoal(userDetails.getUsername(), type, request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", goal);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
