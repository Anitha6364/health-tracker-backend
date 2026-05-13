package com.healthtracker.service;

import com.healthtracker.model.Challenge;
import com.healthtracker.model.Metric;
import com.healthtracker.repository.ChallengeRepository;
import com.healthtracker.repository.MetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChallengeService {

    private final ChallengeRepository challengeRepository;
    private final MetricRepository metricRepository;

    public List<Challenge> getChallenges() {
        List<Challenge> challenges = challengeRepository.findByIsPublic(Boolean.TRUE);

        if (challenges.isEmpty()) {
            challenges = seedDefaultChallenges();
        }

        return challenges;
    }

    public Challenge joinChallenge(String userId, String challengeId) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("Challenge not found"));

        boolean alreadyJoined = challenge.getParticipants().stream()
                .anyMatch(p -> p.getUserId().equals(userId));

        if (!alreadyJoined) {
            Challenge.Participant participant = Challenge.Participant.builder()
                    .userId(userId)
                    .progress(0.0)
                    .joinedAt(LocalDateTime.now())
                    .build();
            challenge.getParticipants().add(participant);
            challengeRepository.save(challenge);
        }

        return challenge;
    }

    public List<Map<String, Object>> getLeaderboard(String userId, String challengeId) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("Challenge not found"));

        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String startDate = LocalDate.now().minusDays(challenge.getDuration() != null ? challenge.getDuration() : 7)
                .format(DateTimeFormatter.ISO_LOCAL_DATE);

        List<Map<String, Object>> leaderboard = new ArrayList<>();

        for (Challenge.Participant participant : challenge.getParticipants()) {
            List<Metric> metrics = metricRepository.findByUserIdAndTypeAndDateBetween(
                    participant.getUserId(), challenge.getType(), startDate, today);

            double totalProgress = metrics.stream().mapToDouble(Metric::getValue).sum();
            double progressPercent = challenge.getTarget() > 0
                    ? Math.min((totalProgress / challenge.getTarget()) * 100, 100)
                    : 0;

            Map<String, Object> entry = new HashMap<>();
            entry.put("userId", participant.getUserId());
            entry.put("progress", totalProgress);
            entry.put("progressPercent", progressPercent);
            entry.put("joinedAt", participant.getJoinedAt());
            entry.put("isCurrentUser", participant.getUserId().equals(userId));
            leaderboard.add(entry);
        }

        leaderboard.sort((a, b) -> Double.compare((Double) b.get("progress"), (Double) a.get("progress")));

        // Add rank
        for (int i = 0; i < leaderboard.size(); i++) {
            leaderboard.get(i).put("rank", i + 1);
        }

        return leaderboard;
    }

    public List<Challenge> getMyChallenges(String userId) {
        return challengeRepository.findByParticipantUserId(userId);
    }

    private List<Challenge> seedDefaultChallenges() {
        List<Challenge> defaults = Arrays.asList(
            Challenge.builder()
                .title("10K Steps Daily")
                .description("Walk 10,000 steps every day for 7 days to build a healthy habit.")
                .type("steps")
                .target(70000.0)
                .unit("steps")
                .duration(7)
                .icon("footprints")
                .isPublic(true)
                .build(),
            Challenge.builder()
                .title("Hydration Hero")
                .description("Drink 2.5 liters of water daily for 14 consecutive days.")
                .type("water")
                .target(35000.0)
                .unit("ml")
                .duration(14)
                .icon("droplets")
                .isPublic(true)
                .build(),
            Challenge.builder()
                .title("Burn 2000 Calories")
                .description("Burn 2000 calories through exercise in 7 days.")
                .type("calories")
                .target(2000.0)
                .unit("kcal")
                .duration(7)
                .icon("flame")
                .isPublic(true)
                .build(),
            Challenge.builder()
                .title("Active 30 Minutes")
                .description("Exercise for at least 30 minutes every day for 10 days.")
                .type("exercise")
                .target(300.0)
                .unit("minutes")
                .duration(10)
                .icon("dumbbell")
                .isPublic(true)
                .build(),
            Challenge.builder()
                .title("Step Master")
                .description("Accumulate 100,000 steps in 10 days — about 10,000 per day.")
                .type("steps")
                .target(100000.0)
                .unit("steps")
                .duration(10)
                .icon("trophy")
                .isPublic(true)
                .build()
        );

        return challengeRepository.saveAll(defaults);
    }
}
