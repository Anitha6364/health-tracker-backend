package com.healthtracker.controller;

import com.healthtracker.dto.MetricRequest;
import com.healthtracker.model.Metric;
import com.healthtracker.service.MetricService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricController {

    private final MetricService metricService;

    @GetMapping("/{type}")
    public ResponseEntity<Map<String, Object>> getMetrics(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            Map<String, Object> data = metricService.getMetrics(userDetails.getUsername(), type, page, limit, startDate, endDate);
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

    @PostMapping("/{type}")
    public ResponseEntity<Map<String, Object>> logMetric(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String type,
            @RequestBody MetricRequest request) {
        try {
            Metric metric = metricService.logMetric(userDetails.getUsername(), type, request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", metric);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateMetric(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id,
            @RequestBody MetricRequest request) {
        try {
            Metric metric = metricService.updateMetric(userDetails.getUsername(), id, request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", metric);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteMetric(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id) {
        try {
            metricService.deleteMetric(userDetails.getUsername(), id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Metric deleted successfully");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
