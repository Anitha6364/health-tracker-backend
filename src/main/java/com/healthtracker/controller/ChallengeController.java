package com.healthtracker.controller;

import com.healthtracker.model.Challenge;
import com.healthtracker.service.ChallengeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/social")
@RequiredArgsConstructor
public class ChallengeController {

    private final ChallengeService challengeService;

    @GetMapping("/challenges")
    public ResponseEntity<Map<String, Object>> getChallenges() {
        try {
            List<Challenge> challenges = challengeService.getChallenges();
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", challenges);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/challenges/{id}/join")
    public ResponseEntity<Map<String, Object>> joinChallenge(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id) {
        try {
            Challenge challenge = challengeService.joinChallenge(userDetails.getUsername(), id);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", challenge);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/leaderboard/{challengeId}")
    public ResponseEntity<Map<String, Object>> getLeaderboard(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String challengeId) {
        try {
            List<Map<String, Object>> leaderboard = challengeService.getLeaderboard(userDetails.getUsername(), challengeId);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", leaderboard);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/my-challenges")
    public ResponseEntity<Map<String, Object>> getMyChallenges(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            List<Challenge> challenges = challengeService.getMyChallenges(userDetails.getUsername());
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", challenges);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
