package com.healthtracker.controller;

import com.healthtracker.dto.MoodRequest;
import com.healthtracker.model.Mood;
import com.healthtracker.service.MoodService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mood")
@RequiredArgsConstructor
public class MoodController {

    private final MoodService moodService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getMoods(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "30") int limit) {
        try {
            List<Mood> moods = moodService.getMoods(userDetails.getUsername(), limit);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", moods);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> logMood(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody MoodRequest request) {
        try {
            Mood mood = moodService.logMood(userDetails.getUsername(), request);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", mood);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteMood(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id) {
        try {
            moodService.deleteMood(userDetails.getUsername(), id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "Mood entry deleted successfully");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/trend")
    public ResponseEntity<Map<String, Object>> getMoodTrend(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<Map<String, Object>> trend = moodService.getMoodTrend(userDetails.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", trend);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
