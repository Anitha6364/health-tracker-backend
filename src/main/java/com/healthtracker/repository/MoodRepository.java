package com.healthtracker.repository;

import com.healthtracker.model.Mood;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MoodRepository extends MongoRepository<Mood, String> {
    List<Mood> findByUserIdOrderByDateDesc(String userId, Pageable pageable);
    List<Mood> findByUserIdAndDateBetween(String userId, String startDate, String endDate);
    List<Mood> findByUserId(String userId);
}
