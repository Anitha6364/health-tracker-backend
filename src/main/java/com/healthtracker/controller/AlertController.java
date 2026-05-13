package com.healthtracker.controller;

import com.healthtracker.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping("/predictive")
    public ResponseEntity<Map<String, Object>> getPredictiveAlerts(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<Map<String, Object>> alerts = alertService.getPredictiveAlerts(userDetails.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", alerts);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/adaptive-goals")
    public ResponseEntity<Map<String, Object>> getAdaptiveGoals(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<Map<String, Object>> suggestions = alertService.getAdaptiveGoals(userDetails.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", suggestions);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
