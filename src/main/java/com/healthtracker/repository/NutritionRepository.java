package com.healthtracker.repository;

import com.healthtracker.model.Nutrition;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NutritionRepository extends MongoRepository<Nutrition, String> {
    List<Nutrition> findByUserIdAndDate(String userId, String date);
    List<Nutrition> findByUserIdAndDateBetween(String userId, String startDate, String endDate);
    List<Nutrition> findByUserId(String userId);
}
