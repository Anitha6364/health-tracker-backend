package com.healthtracker.repository;

import com.healthtracker.model.Goal;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface GoalRepository extends MongoRepository<Goal, String> {
    List<Goal> findByUserId(String userId);
    Optional<Goal> findByUserIdAndType(String userId, String type);
}
