package com.healthtracker.service;

import com.healthtracker.dto.MoodRequest;
import com.healthtracker.model.Mood;
import com.healthtracker.repository.MoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class MoodService {

    private final MoodRepository moodRepository;

    public List<Mood> getMoods(String userId, int limit) {
        return moodRepository.findByUserIdOrderByDateDesc(userId, PageRequest.of(0, limit));
    }

    public Mood logMood(String userId, MoodRequest request) {
        String date = request.getDate() != null ? request.getDate()
                : LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        Mood mood = Mood.builder()
                .userId(userId)
                .emotion(request.getEmotion())
                .score(request.getScore())
                .energy(request.getEnergy())
                .note(request.getNote())
                .tags(request.getTags() != null ? request.getTags() : new ArrayList<>())
                .date(date)
                .build();

        return moodRepository.save(mood);
    }

    public void deleteMood(String userId, String id) {
        Mood mood = moodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mood not found"));

        if (!mood.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        moodRepository.deleteById(id);
    }

    public List<Map<String, Object>> getMoodTrend(String userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String fourteenDaysAgo = LocalDate.now().minusDays(13).format(DateTimeFormatter.ISO_LOCAL_DATE);

        List<Mood> moods = moodRepository.findByUserIdAndDateBetween(userId, fourteenDaysAgo, today);
        Map<String, List<Mood>> byDate = moods.stream()
                .collect(Collectors.groupingBy(Mood::getDate));

        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 13; i >= 0; i--) {
            String date = LocalDate.now().minusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE);
            List<Mood> dayMoods = byDate.getOrDefault(date, new ArrayList<>());

            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date);

            if (!dayMoods.isEmpty()) {
                double avgScore = dayMoods.stream()
                        .filter(m -> m.getScore() != null)
                        .mapToInt(Mood::getScore).average().orElse(0);
                double avgEnergy = dayMoods.stream()
                        .filter(m -> m.getEnergy() != null)
                        .mapToInt(Mood::getEnergy).average().orElse(0);
                dayData.put("avgScore", avgScore);
                dayData.put("avgEnergy", avgEnergy);
                dayData.put("count", dayMoods.size());
                dayData.put("emotions", dayMoods.stream().map(Mood::getEmotion).collect(Collectors.toList()));
            } else {
                dayData.put("avgScore", null);
                dayData.put("avgEnergy", null);
                dayData.put("count", 0);
                dayData.put("emotions", new ArrayList<>());
            }

            trend.add(dayData);
        }

        return trend;
    }

    public List<Mood> getAllMoods(String userId) {
        return moodRepository.findByUserId(userId);
    }
}
